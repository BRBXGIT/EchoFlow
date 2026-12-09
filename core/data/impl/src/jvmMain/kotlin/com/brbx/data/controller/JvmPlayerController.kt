package com.brbx.data.controller

import com.brbx.core_common.utils.coerceAt0
import com.brbx.data.provider.PlayerProvider
import com.brbx.data.resolver.VlcMediaResolver
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestError
import com.brbx.domain.model.enums.isPlaying
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.base.State

internal class JvmPlayerController(
    private val playerProvider: PlayerProvider,
    private val mediaResolver: VlcMediaResolver,
    dispatcherMainImmediate: CoroutineDispatcher,
) : BasePlayerController(dispatcherMainImmediate) {

    private lateinit var player: MediaPlayer

    private var playbackJob: Job? = null
    private var hasRetriedPlaybackError: Boolean = false
    private var isListenerAttached: Boolean = false

    private val playerListener = object : MediaPlayerEventAdapter() {
        override fun playing(mediaPlayer: MediaPlayer) {
            scope.launch {
                hasRetriedPlaybackError = false
                handlePlayStateChange(isPlaying = true, status = PlaybackStatus.Playing)
            }
        }

        override fun paused(mediaPlayer: MediaPlayer) {
            scope.launch {
                handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Stopped)
            }
        }

        override fun stopped(mediaPlayer: MediaPlayer) {
            scope.launch {
                handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Stopped)
            }
        }

        override fun finished(mediaPlayer: MediaPlayer) {
            scope.launch {
                handleTrackFinished()
            }
        }

        override fun error(mediaPlayer: MediaPlayer) {
            scope.launch {
                handleRuntimePlayerError()
            }
        }
    }

    init { setupPlayer() }

    // --- Playback Commands ---

    override fun pause() =
        player.controls().setPause(true)

    override fun resume() = when (player.status().state()) {
        State.PAUSED -> player.controls().play()
        State.PLAYING -> Unit
        State.ENDED, State.STOPPED, State.NOTHING_SPECIAL, State.ERROR, null -> {
            if (currentQueue.isNotEmpty()) {
                val index = if (currentTrackIndex in currentQueue.indices) currentTrackIndex else 0
                playTrackAtIndex(index = index, fromStart = true)
            } else {
                Unit
            }
        }
        else -> player.controls().play()
    }

    override fun getCurrentPositionMs(): Long =
        player.status().time().coerceAt0()

    override fun seekTo(positionMs: Long) =
        positionMs.coerceAt0().let { pos ->
            player.controls().setTime(pos)
            updatePosition(positionMs = pos)
        }

    override fun skipToNext() {
        val nextIndex = currentTrackIndex + 1
        when {
            nextIndex in currentQueue.indices -> playTrackAtIndex(nextIndex)
            currentRepeatMode() == RepeatMode.All && currentQueue.isNotEmpty() -> playTrackAtIndex(0)
        }
    }

    override fun skipToPrevious() = when {
        getCurrentPositionMs() > SEEK_TO_PREVIOUS_THRESHOLD_MS -> seekTo(0L)
        currentTrackIndex - 1 in currentQueue.indices -> playTrackAtIndex(currentTrackIndex - 1)
        currentRepeatMode() == RepeatMode.All && currentQueue.isNotEmpty() -> playTrackAtIndex(currentQueue.lastIndex)
        else -> seekTo(0L)
    }

    override fun toggleRepeatMode() =
        updateRepeatMode(repeatMode = currentRepeatMode().next())

    // --- Queue Commands ---

    override fun onTrackAdded(track: Track, insertIndex: Int) {
        val state = player.status().state()
        if (
            currentQueue.size == 1 ||
            state == State.ENDED ||
            state == State.STOPPED ||
            state == State.NOTHING_SPECIAL
        ) {
            playTrackAtIndex(insertIndex)
        }
    }

    override fun clearQueue() {
        playbackJob?.cancel()
        player.controls().stop()
        super.clearQueue()
    }

    override fun initializeQueue(tracks: List<Track>, startIndex: Int) =
        playTrackAtIndex(startIndex)

    // --- Internal Playback & Error Handling ---

    private fun setupPlayer() =
        scope.launch {
            val mediaPlayer = playerProvider.getPlayer()
            if (!isListenerAttached) {
                mediaPlayer.events().addMediaPlayerEventListener(playerListener)
                isListenerAttached = true
            }
            player = mediaPlayer
            if (currentQueue.isEmpty()) {
                updatePlaybackStatus()
            }
        }

    private fun handleTrackFinished() {
        val nextIndex = currentTrackIndex + 1
        when {
            currentRepeatMode() == RepeatMode.One && currentTrackIndex in currentQueue.indices ->
                playTrackAtIndex(currentTrackIndex)
            nextIndex in currentQueue.indices ->
                playTrackAtIndex(nextIndex)
            currentRepeatMode() == RepeatMode.All && currentQueue.isNotEmpty() ->
                playTrackAtIndex(0)
            else ->
                handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Idle)
        }
    }

    private fun playTrackAtIndex(
        index: Int,
        fromStart: Boolean = true,
        resumePositionMs: Long = 0L,
    ) {
        if (index !in currentQueue.indices) return
        currentTrackIndex = index
        val track = currentQueue[index]
        val startMs = if (fromStart) 0L else resumePositionMs.coerceAt0()

        reduce {
            copy(
                currentTrack = track.toPlaybackTrack(status = PlaybackStatus.Idle),
                queue = currentQueue,
                progress = track.toProgress(positionMs = startMs),
                error = null,
            )
        }

        playbackJob?.cancel()
        playbackJob = scope.launch {
            mediaResolver.resolveMedia(urn = track.urn, startTimeMs = startMs).fold(
                onError = { error ->
                    reduce {
                        updateTrack { copy(status = PlaybackStatus.Idle) }
                            .copy(error = error)
                    }
                },
                onSuccess = { media ->
                    player.media().play(media.url, *media.options.toTypedArray())
                },
            )
        }
    }

    private fun handleRuntimePlayerError() =
        if (!hasRetriedPlaybackError && currentTrackIndex in currentQueue.indices) {
            hasRetriedPlaybackError = true
            playTrackAtIndex(
                index = currentTrackIndex,
                fromStart = false,
                resumePositionMs = getCurrentPositionMs(),
            )
        } else {
            hasRetriedPlaybackError = false
            reduce {
                updateTrack { copy(status = PlaybackStatus.Idle) }
                    .copy(error = RequestError.Unknown)
            }
        }

    private fun updatePlaybackStatus() {
        val status = resolvePlaybackStatus()
        handlePlayStateChange(
            isPlaying = status.isPlaying(),
            status = status,
        )
    }

    private fun resolvePlaybackStatus(): PlaybackStatus = when (player.status().state()) {
        State.PLAYING -> PlaybackStatus.Playing
        State.PAUSED -> PlaybackStatus.Stopped
        else -> PlaybackStatus.Idle
    }

    private fun currentRepeatMode(): RepeatMode =
        playerState.value.controls.repeatMode
}