package com.brbx.data.controller

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.brbx.data.common.toRequestException
import com.brbx.data.provider.PlayerProvider
import com.brbx.data.repository.AuthRepository
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.common.onException
import com.brbx.domain.model.common.onSuccess
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.RequestException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal const val echoFlowTrackScheme = "echoflow-track"

internal class AndroidPlayerController(
    private val context: Context,
    private val player: ExoPlayer,
    private val playerProvider: PlayerProvider,
    private val authRepository: AuthRepository,
    private val dispatcherIo: CoroutineDispatcher,
    private val dispatcherMainImmediate: CoroutineDispatcher,
) : BasePlayerController(dispatcherMainImmediate) {

    private var tokenUpdaterJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) =
            updateTrackAndPosition()

        override fun onIsPlayingChanged(isPlaying: Boolean) =
            handlePlayStateChange(isPlaying = isPlaying, status = resolvePlaybackStatus())

        override fun onPlaybackStateChanged(playbackState: Int) =
            updatePlaybackStatus()

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) = updatePosition(positionMs = newPosition.positionMs)

        override fun onPlayerError(error: PlaybackException) =
            handlePlayerExceptions(exception = error)

        override fun onRepeatModeChanged(repeatMode: Int) =
            updateRepeatMode(repeatMode = repeatMode.toDomainRepeatMode())
    }

    init {
        initializePlayer()
        startPlaybackService()
    }

    // --- Playback Commands ---

    override fun pause() = player.pause()

    override fun resume() {
        startPlaybackService()
        when (player.playbackState) {
            Player.STATE_ENDED -> player.seekTo(0, 0L)
            Player.STATE_IDLE -> player.prepare()
        }
        player.play()
    }

    override fun getCurrentPositionMs(): Long = player.currentPosition

    override fun seekTo(positionMs: Long) =
        positionMs.coerceAt0().let { pos ->
            player.seekTo(pos)
            updatePosition(positionMs = pos)
        }

    override fun skipToNext() =
        if (player.hasNextMediaItem()) player.seekToNextMediaItem() else Unit

    override fun skipToPrevious() = when {
        player.currentPosition > SEEK_TO_PREVIOUS_THRESHOLD_MS -> player.seekTo(0L)
        player.hasPreviousMediaItem() -> player.seekToPreviousMediaItem()
        else -> player.seekTo(0L)
    }

    // --- Queue Commands ---

    override fun onTrackAdded(track: Track, insertIndex: Int) {
        player.addMediaItem(insertIndex, track.mapToMediaItem())
        if (player.playbackState == Player.STATE_ENDED) {
            player.seekToDefaultPosition(insertIndex)
            player.play()
        }
    }

    override fun onQueueReordered() {
        val activePlayerIndex = player.currentMediaItemIndex
        if (player.mediaItemCount == 0 || activePlayerIndex !in 0 until player.mediaItemCount) return

        val itemsBefore = currentQueue
            .subList(0, currentTrackIndex)
            .map { it.mapToMediaItem() }
        val itemsAfter = currentQueue
            .subList(currentTrackIndex + 1, currentQueue.size)
            .map { it.mapToMediaItem() }

        player.replaceMediaItems(activePlayerIndex + 1, player.mediaItemCount, itemsAfter)
        player.replaceMediaItems(0, activePlayerIndex, itemsBefore)
    }

    override fun clearQueue() {
        player.stop()
        player.clearMediaItems()
        super.clearQueue()
    }

    override fun initializeQueue(tracks: List<Track>, startIndex: Int) {
        startPlaybackService()
        val activeTrack = tracks.getOrNull(startIndex)

        player.setMediaItems(tracks.map { it.mapToMediaItem() }, startIndex, 0L)
        player.prepare()
        player.play()

        reduce {
            copy(
                currentTrack = activeTrack.toPlaybackTrack(status = PlaybackStatus.Playing),
                queue = tracks,
                progress = activeTrack.toProgress(positionMs = 0L),
                exception = null,
            )
        }
    }

    // --- State Resolution & Event Updates ---

    private fun updateTrackAndPosition() {
        currentTrackIndex = player.currentMediaItemIndex
        val activeTrack = currentQueue.getOrNull(currentTrackIndex)
        val positionMs = getCurrentPositionMs().coerceAt0()

        reduce {
            copy(
                currentTrack = activeTrack.toPlaybackTrack(status = resolvePlaybackStatus()),
                progress = activeTrack.toProgress(positionMs = positionMs),
            )
        }
    }

    private fun updatePlaybackStatus() {
        currentTrackIndex = player.currentMediaItemIndex
        handlePlayStateChange(
            isPlaying = player.isPlaying,
            status = resolvePlaybackStatus(),
        )
    }

    private fun resolvePlaybackStatus(): PlaybackStatus = when {
        player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED -> PlaybackStatus.Idle
        player.playWhenReady -> PlaybackStatus.Playing
        else -> PlaybackStatus.Stopped
    }

    // --- Controls ---

    override fun toggleRepeatMode() {
        val nextMode = player.repeatMode.toDomainRepeatMode().next()
        player.repeatMode = nextMode.toExoRepeatMode()
    }

    // --- Setup & Error Handling ---

    private fun initializePlayer() {
        playerProvider.onFailedUrlException = { e -> updateException(exception = e) }
        player.addListener(playerListener)
        updatePlaybackStatus()
    }

    private fun handlePlayerExceptions(exception: PlaybackException) {
        val requestException = when (val cause = exception.cause) {
            is HttpDataSource.InvalidResponseCodeException -> cause.responseCode.toRequestException()
            else -> RequestException.Unknown
        }
        if (requestException == RequestException.Unauthorized) {
            tokenUpdaterJob?.cancel()
            tokenUpdaterJob = scope.launch(dispatcherIo) {
                authRepository.refreshTokens() onSuccess {
                    withContext(dispatcherMainImmediate) {
                        updateException(exception = null)
                        player.prepare()
                        player.play()
                    }
                } onException { e ->
                    updateException(exception = e)
                }
            }
        } else {
            updateException(exception = requestException)
        }
    }

    private fun startPlaybackService() =
        context.startService(Intent(context, PlaybackService::class.java))

    // --- Mappers ---

    private fun Track.mapToMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(user?.name ?: "unknown")
            .setArtworkUri(
                (highResArtworkUrl ?: artworkUrl)
                    ?.takeIf { it.isNotBlank() }
                    ?.toUri()
            )
            .build()

        return MediaItem.Builder()
            .setMediaId(urn)
            .setUri("$echoFlowTrackScheme://$urn".toUri())
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .setMediaMetadata(metadata)
            .setTag(this)
            .build()
    }

    private fun Int.toDomainRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ONE -> RepeatMode.One
        Player.REPEAT_MODE_ALL -> RepeatMode.All
        else -> RepeatMode.Off
    }

    private fun RepeatMode.toExoRepeatMode(): Int = when (this) {
        RepeatMode.Off -> Player.REPEAT_MODE_OFF
        RepeatMode.All -> Player.REPEAT_MODE_ALL
        RepeatMode.One -> Player.REPEAT_MODE_ONE
    }
}

// Public cause needed in manifest
class PlaybackService : MediaSessionService(), KoinComponent {

    private val player by inject<ExoPlayer>()
    private val intentProvider by inject<MediaServiceIntentProvider>()

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val session = MediaSession.Builder(this, player)
            .setSessionActivity(intentProvider.provideSessionActivityIntent())
            .build()
        mediaSession = session
        addSession(session)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val sessionPlayer = mediaSession?.player
        if (
            sessionPlayer == null ||
            !sessionPlayer.playWhenReady ||
            sessionPlayer.playbackState == Player.STATE_IDLE ||
            sessionPlayer.playbackState == Player.STATE_ENDED
        ) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        mediaSession?.run {
            removeSession(this)
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}

internal interface MediaServiceIntentProvider {
    fun provideSessionActivityIntent(): PendingIntent
}

internal class MediaServiceIntentProviderImpl(
    private val context: Context,
) : MediaServiceIntentProvider {
    override fun provideSessionActivityIntent(): PendingIntent {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(context, Class.forName("com.brbx.echoflow.MainActivity"))

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}