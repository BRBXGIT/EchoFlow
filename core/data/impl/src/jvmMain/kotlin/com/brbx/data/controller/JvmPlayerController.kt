package com.brbx.data.controller

import com.brbx.data.common.NetworkConstants
import com.brbx.data.datasource.AuthTokenDataSource
import com.brbx.data.loader.TrackStreamsLoader
import com.brbx.data.repository.AuthRepository
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.base.State

internal class JvmPlayerController(
    private val player: MediaPlayer,
    private val tokensSource: AuthTokenDataSource,
    private val streamsLoader: TrackStreamsLoader,
    private val authRepository: AuthRepository,
    private val dispatcherMainImmediate: CoroutineDispatcher,
    private val dispatcherIo: CoroutineDispatcher,
) : BasePlayerController(dispatcherMainImmediate) {

    private var playbackJob: Job? = null
    private var tokenUpdaterJob: Job? = null
    private var isRetryingAfterAuthError: Boolean = false

    private val playerListener = object : MediaPlayerEventAdapter() {
        override fun playing(mediaPlayer: MediaPlayer) {
            isRetryingAfterAuthError = false
            handlePlayStateChange(isPlaying = true, status = PlaybackStatus.Playing)
        }

        override fun paused(mediaPlayer: MediaPlayer) =
            handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Stopped)

        override fun stopped(mediaPlayer: MediaPlayer) =
            handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Stopped)

        override fun finished(mediaPlayer: MediaPlayer) {
            val nextIndex = currentTrackIndex + 1
            if (nextIndex in currentQueue.indices) {
                playTrackAtIndex(nextIndex)
            } else {
                handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Idle)
            }
        }

        override fun error(mediaPlayer: MediaPlayer) =
            handlePlayerError()

        override fun timeChanged(mediaPlayer: MediaPlayer, newTime: Long) =
            updatePosition(positionMs = newTime.coerceAt0())
    }

    init {
        initializePlayer()
    }

    // --- Playback Commands ---

    override fun pause() {
        player.controls().setPause(true)
        updatePlaybackStatus()
    }

    override fun resume() {
        when (player.status().state()) {
            State.ENDED, State.STOPPED -> playTrackAtIndex(currentTrackIndex, fromStart = true)
            State.PAUSED -> player.controls().play()
            State.NOTHING_SPECIAL, State.ERROR, null -> {
                if (currentQueue.isNotEmpty()) {
                    val index = if (currentTrackIndex in currentQueue.indices) currentTrackIndex else 0
                    playTrackAtIndex(index, fromStart = true)
                }
            }
            State.PLAYING -> Unit
            else -> player.controls().play()
        }
        updatePlaybackStatus()
    }

    override fun getCurrentPositionMs(): Long =
        player.status().time().coerceAt0()

    override fun seekTo(positionMs: Long) {
        val pos = positionMs.coerceAt0()
        player.controls().setTime(pos)
        updatePosition(positionMs = pos)
    }

    override fun skipToNext() {
        val nextIndex = currentTrackIndex + 1
        if (nextIndex in currentQueue.indices) {
            playTrackAtIndex(nextIndex)
        }
    }

    override fun skipToPrevious() = when {
        getCurrentPositionMs() > SEEK_TO_PREVIOUS_THRESHOLD_MS -> seekTo(0L)
        currentTrackIndex - 1 in currentQueue.indices -> playTrackAtIndex(currentTrackIndex - 1)
        else -> seekTo(0L)
    }

    // --- Queue Commands ---

    override fun onTrackAdded(track: Track, insertIndex: Int) {
        if (
            currentQueue.size == 1 ||
            player.status().state() == State.ENDED ||
            player.status().state() == State.STOPPED ||
            player.status().state() == State.NOTHING_SPECIAL
        ) {
            playTrackAtIndex(insertIndex)
        }
    }

    override fun clearQueue() {
        playbackJob?.cancel()
        tokenUpdaterJob?.cancel()
        player.controls().stop()
        super.clearQueue()
    }

    override fun initializeQueue(tracks: List<Track>, startIndex: Int) {
        currentQueue = tracks
        val targetIndex = startIndex.coerceIn(0, tracks.lastIndex)
        playTrackAtIndex(targetIndex)
    }

    // --- Track Loading, Playback & Error Handling ---

    private fun playTrackAtIndex(index: Int, fromStart: Boolean = true) {
        if (index !in currentQueue.indices) return
        currentTrackIndex = index
        val track = currentQueue[index]

        reduce {
            copy(
                queue = currentQueue,
                currentTrack = track,
                currentPositionMs = if (fromStart) 0L else currentPositionMs,
                status = PlaybackStatus.Idle,
                exception = null,
            )
        }

        playbackJob?.cancel()
        playbackJob = scope.launch(dispatcherIo) {
            loadAndPlayTrack(track, seekToMs = if (fromStart) 0L else null)
        }
    }

    private suspend fun loadAndPlayTrack(track: Track, seekToMs: Long? = null) {
        val streamResult = streamsLoader.load(track.urn)

        val streamUrl = streamResult.fold(
            onException = { exception ->
                handleLoadException(exception, track, seekToMs)
                return
            },
            onSuccess = { it },
        )

        if (streamUrl.isNullOrBlank()) {
            withContext(dispatcherMainImmediate) {
                reduce { copy(exception = RequestException.Unknown, status = PlaybackStatus.Idle) }
            }
            return
        }

        val token = tokensSource.tokens.first()?.access

        withContext(dispatcherMainImmediate) {
            val options = buildList {
                if (!token.isNullOrBlank()) {
                    add(":http-custom-headers=${NetworkConstants.AuthHeader}: ${NetworkConstants.bearerAuth(token)}\r\n")
                }
                if (seekToMs != null && seekToMs > 0L) {
                    add(":start-time=${seekToMs / 1000}")
                }
            }

            player.media().play(streamUrl, *options.toTypedArray())
            updatePlaybackStatus()
        }
    }

    private suspend fun handleLoadException(
        exception: RequestException,
        track: Track,
        seekToMs: Long?,
    ) =
        if (exception == RequestException.Unauthorized) {
            refreshTokensAndRetry(track, seekToMs)
        } else {
            withContext(dispatcherMainImmediate) {
                reduce { copy(exception = exception, status = PlaybackStatus.Idle) }
            }
        }

    private suspend fun refreshTokensAndRetry(track: Track, seekToMs: Long?) {
        if (isRetryingAfterAuthError) {
            isRetryingAfterAuthError = false
            withContext(dispatcherMainImmediate) {
                reduce { copy(exception = RequestException.Unauthorized, status = PlaybackStatus.Idle) }
            }
            return
        }
        isRetryingAfterAuthError = true

        val refreshResult = authRepository.refreshTokens()
        refreshResult.fold(
            onException = { e ->
                isRetryingAfterAuthError = false
                withContext(dispatcherMainImmediate) {
                    reduce { copy(exception = e, status = PlaybackStatus.Idle) }
                }
            },
            onSuccess = {
                withContext(dispatcherMainImmediate) {
                    reduce { copy(exception = null) }
                }
                loadAndPlayTrack(track, seekToMs)
            },
        )
    }

    private fun handlePlayerError() {
        val track = currentQueue.getOrNull(currentTrackIndex) ?: return
        val currentPos = getCurrentPositionMs()
        if (!isRetryingAfterAuthError) {
            tokenUpdaterJob?.cancel()
            tokenUpdaterJob = scope.launch(dispatcherIo) {
                refreshTokensAndRetry(track, currentPos)
            }
        } else {
            isRetryingAfterAuthError = false
            reduce { copy(exception = RequestException.Unknown, status = PlaybackStatus.Idle) }
        }
    }

    private fun initializePlayer() {
        player.events().addMediaPlayerEventListener(playerListener)
        updatePlaybackStatus()
    }

    private fun updatePlaybackStatus() {
        val status = resolvePlaybackStatus()
        handlePlayStateChange(
            isPlaying = status == PlaybackStatus.Playing,
            status = status,
        )
    }

    private fun resolvePlaybackStatus(): PlaybackStatus = when (player.status().state()) {
        State.PLAYING -> PlaybackStatus.Playing
        State.PAUSED -> PlaybackStatus.Stopped
        else -> PlaybackStatus.Idle
    }
}
