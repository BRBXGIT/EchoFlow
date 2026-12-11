package com.brbx.data.service

import android.content.Intent
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.brbx.core_common.dispatchers.DispatcherQualifier
import com.brbx.data.common.toRequestError
import com.brbx.data.factory.PlayerFactory
import com.brbx.data.repository.ScAuthRepository
import com.brbx.domain.model.common.onError
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.model.enums.RequestError
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// Public cause needed in manifest
class PlaybackService : MediaSessionService(), KoinComponent {

    private val playerFactory by inject<PlayerFactory>()
    private val intentProvider by inject<MediaServiceIntentProvider>()
    private val scAuthRepository by inject<ScAuthRepository>()
    private val dispatcherDefault by inject<CoroutineDispatcher>(qualifier = DispatcherQualifier.Default)
    private val dispatcherMainImmediate by inject<CoroutineDispatcher>(qualifier = DispatcherQualifier.MainImmediate)

    private val serviceScope by lazy { CoroutineScope(dispatcherMainImmediate + SupervisorJob()) }

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var tokenRefreshJob: Job? = null
    private var publishedError: RequestError? = null

    @Volatile
    private var lastStreamError: RequestError? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_BUFFERING) {
                clearErrors()
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                clearErrors()
            }
        }

        override fun onPlayerError(error: PlaybackException) =
            handlePlayerError(error)
    }

    private val sessionCallback = object : MediaSession.Callback {
        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: List<MediaItem>,
        ): ListenableFuture<List<MediaItem>> =
            Futures.immediateFuture(mediaItems.map(::resolvePlayableMediaItem))
    }

    override fun onCreate() {
        super.onCreate()
        initializeSession()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (shouldStopOnTaskRemoved(mediaSession?.player)) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        releaseSession()
        super.onDestroy()
    }

    // --- Session Lifecycle ---

    private fun initializeSession() {
        val player = playerFactory.createPlayer(
            context = this,
            onStreamError = ::onStreamError,
        )
        player.addListener(playerListener)

        val session = MediaSession.Builder(this, player)
            .setSessionActivity(intentProvider.provideSessionActivityIntent())
            .setCallback(sessionCallback)
            .build()

        exoPlayer = player
        mediaSession = session
    }

    private fun releaseSession() {
        serviceScope.cancel()
        mediaSession?.run {
            player.removeListener(playerListener)
            player.release()
            release()
        }
        mediaSession = null
        exoPlayer = null
    }

    private fun shouldStopOnTaskRemoved(player: Player?): Boolean =
        player == null ||
            !player.playWhenReady ||
            player.playbackState == Player.STATE_IDLE ||
            player.playbackState == Player.STATE_ENDED

    // --- Media Resolution ---

    private fun resolvePlayableMediaItem(item: MediaItem): MediaItem {
        if (item.localConfiguration != null) return item
        val uri = item.requestMetadata.mediaUri
            ?: PlaybackSessionContract.trackUriString(item.mediaId).toUri()
        return item.buildUpon()
            .setUri(uri)
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .build()
    }

    // --- Error Handling ---

    private fun onStreamError(error: RequestError) {
        lastStreamError = error
    }

    private fun handlePlayerError(error: PlaybackException) {
        val requestError = resolveRequestError(error)
        if (requestError == RequestError.Unauthorized) {
            refreshTokensAndRetry()
        } else {
            publishError(requestError)
        }
    }

    private fun resolveRequestError(error: PlaybackException): RequestError {
        val streamError = lastStreamError
        lastStreamError = null
        return when (val cause = error.cause) {
            is HttpDataSource.InvalidResponseCodeException -> cause.responseCode.toRequestError()
            else -> streamError ?: RequestError.Unknown
        }
    }

    private fun refreshTokensAndRetry() {
        tokenRefreshJob?.cancel()
        tokenRefreshJob = serviceScope.launch(dispatcherDefault) {
            scAuthRepository.refreshTokens() onSuccess {
                withContext(dispatcherMainImmediate) {
                    publishError(error = null)
                    exoPlayer?.run {
                        prepare()
                        play()
                    }
                }
            } onError { error ->
                withContext(dispatcherMainImmediate) {
                    publishError(error = error)
                }
            }
        }
    }

    private fun clearErrors() {
        lastStreamError = null
        publishError(error = null)
    }

    private fun publishError(error: RequestError?) {
        if (publishedError == error) return
        publishedError = error
        mediaSession?.sessionExtras = error.toSessionExtras()
    }
}
