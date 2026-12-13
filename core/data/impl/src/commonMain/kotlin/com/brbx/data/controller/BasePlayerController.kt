package com.brbx.data.controller

import com.brbx.core_common.utils.coerceAt0
import com.brbx.domain.model.PlaybackTrack
import com.brbx.domain.model.PlayerProgress
import com.brbx.domain.model.PlayerState
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

internal abstract class BasePlayerController(
    dispatcherMainImmediate: CoroutineDispatcher,
) : PlayerController {

    protected val scope = CoroutineScope(dispatcherMainImmediate + SupervisorJob())

    private val _state = MutableStateFlow(PlayerState())
    final override val playerState = _state.asStateFlow()

    protected var originalQueue: List<Track> = emptyList()
    protected var currentQueue: List<Track> = emptyList()
    protected var currentTrackIndex: Int = -1

    private var positionUpdateJob: Job? = null

    // --- Queue Management ---

    final override fun setQueue(tracks: List<Track>, startIndex: Int) =
        if (tracks.isEmpty()) clearQueue() else prepareAndInitializeQueue(tracks, startIndex)

    final override fun addToQueue(track: Track?) {
        val t = track ?: return
        if (currentQueue.isEmpty()) return setQueue(listOf(t), 0)

        val insertIndex = currentQueue.size
        originalQueue = originalQueue + t
        currentQueue = currentQueue + t
        reduce { copy(queue = currentQueue) }

        onTrackAdded(t, insertIndex)
    }

    final override fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        if (fromIndex !in currentQueue.indices || toIndex !in currentQueue.indices) return

        val reorderedQueue = currentQueue.toMutableList().apply {
            add(toIndex, removeAt(fromIndex))
        }
        currentQueue = reorderedQueue
        if (!isShuffleEnabled()) {
            originalQueue = reorderedQueue
        }

        currentTrackIndex = when (currentTrackIndex) {
            fromIndex -> toIndex
            in (fromIndex + 1)..toIndex -> currentTrackIndex - 1
            in toIndex..<fromIndex -> currentTrackIndex + 1
            else -> currentTrackIndex
        }

        reduce { copy(queue = currentQueue) }
        onQueueItemMoved(fromIndex = fromIndex, toIndex = toIndex)
    }

    final override fun toggleShuffleMode() {
        val enableShuffle = !isShuffleEnabled()
        if (currentQueue.isEmpty()) {
            updateShuffleMode(isEnabled = enableShuffle)
            return
        }

        val activeIndex = currentTrackIndex.coerceIn(0, currentQueue.lastIndex)
        val activeTrack = currentQueue[activeIndex]

        if (enableShuffle) {
            currentQueue = currentQueue.shuffledFrom(activeIndex)
            currentTrackIndex = 0
        } else {
            currentQueue = originalQueue
            currentTrackIndex = originalQueue.indexOf(activeTrack).coerceAt0()
        }

        reduce {
            updateControls { copy(isShuffleEnabled = enableShuffle) }
                .copy(queue = currentQueue)
        }

        onQueueReordered()
    }

    private fun prepareAndInitializeQueue(tracks: List<Track>, startIndex: Int) {
        originalQueue = tracks
        val targetIndex = startIndex.coerceIn(0, tracks.lastIndex)

        if (isShuffleEnabled()) {
            currentQueue = tracks.shuffledFrom(targetIndex)
            currentTrackIndex = 0
        } else {
            currentQueue = tracks
            currentTrackIndex = targetIndex
        }

        initializeQueue(tracks = currentQueue, startIndex = currentTrackIndex)
    }

    protected open fun clearQueue() {
        originalQueue = emptyList()
        currentQueue = emptyList()
        currentTrackIndex = -1
        stopPositionUpdates()
        reduce {
            PlayerState(controls = controls)
        }
    }

    protected open fun onQueueReordered() = Unit

    protected open fun onQueueItemMoved(fromIndex: Int, toIndex: Int) = Unit

    protected abstract fun initializeQueue(tracks: List<Track>, startIndex: Int)

    protected abstract fun onTrackAdded(track: Track, insertIndex: Int)

    // --- State & Position Updates ---

    protected abstract fun getCurrentPositionMs(): Long

    protected fun reduce(transform: PlayerState.() -> PlayerState) =
        _state.update(function = transform)

    protected fun updatePosition(positionMs: Long) = reduce {
        updateProgress {
            copy(currentPositionMs = positionMs.coerceProgress(durationMs))
        }
    }

    protected fun updateRepeatMode(repeatMode: RepeatMode) = reduce {
        updateControls { copy(repeatMode = repeatMode) }
    }

    protected fun updateShuffleMode(isEnabled: Boolean) = reduce {
        updateControls { copy(isShuffleEnabled = isEnabled) }
    }

    protected fun updateError(error: RequestError?) = reduce {
        copy(error = error)
    }

    protected fun handlePlayStateChange(isPlaying: Boolean, status: PlaybackStatus) {
        val activeTrack = if (currentQueue.isEmpty()) {
            null
        } else {
            currentQueue.getOrNull(currentTrackIndex) ?: _state.value.currentTrack?.track
        }
        val positionMs = getCurrentPositionMs().coerceAt0()

        reduce {
            copy(
                currentTrack = activeTrack.toPlaybackTrack(status = status),
                progress = activeTrack.toProgress(positionMs = positionMs),
            )
        }
        if (isPlaying) startPositionUpdates() else stopPositionUpdates()
    }

    protected fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = scope.launch {
            while (isActive) {
                updatePosition(positionMs = getCurrentPositionMs())
                delay(duration = POSITION_UPDATE_INTERVAL_MS.milliseconds)
            }
        }
    }

    protected fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    // --- Helpers & Constants ---

    protected fun isShuffleEnabled(): Boolean =
        _state.value.controls.isShuffleEnabled

    protected fun Track?.toPlaybackTrack(status: PlaybackStatus): PlaybackTrack? =
        this?.let { track ->
            PlaybackTrack(
                track = track,
                status = status,
            )
        }

    protected fun Track?.toProgress(positionMs: Long): PlayerProgress {
        val durationMs = this?.duration?.coerceAt0() ?: 0L
        return PlayerProgress(
            currentPositionMs = positionMs.coerceProgress(durationMs),
            durationMs = durationMs,
        )
    }

    private fun Long.coerceProgress(durationMs: Long): Long =
        if (durationMs > 0L) coerceIn(0L, durationMs) else coerceAt0()

    private fun <T> List<T>.shuffledFrom(startIndex: Int): List<T> =
        if (isEmpty() || startIndex !in indices) {
            shuffled()
        } else {
            val activeItem = this[startIndex]
            val remaining = filterIndexed { index, _ -> index != startIndex }.shuffled()
            listOf(activeItem) + remaining
        }

    companion object {
        protected const val POSITION_UPDATE_INTERVAL_MS = 200L
        protected const val SEEK_TO_PREVIOUS_THRESHOLD_MS = 5000L
    }
}