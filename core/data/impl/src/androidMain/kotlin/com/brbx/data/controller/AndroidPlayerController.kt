package com.brbx.data.controller

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.brbx.core.data.impl.R
import com.brbx.core_common.utils.coerceAt0
import com.brbx.data.service.PlaybackService
import com.brbx.data.service.PlaybackSessionContract
import com.brbx.data.service.toRequestError
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class AndroidPlayerController(
    private val context: Context,
    dispatcherMainImmediate: CoroutineDispatcher,
) : BasePlayerController(dispatcherMainImmediate), PlayerSessionConnection {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var controllerDeferred: CompletableDeferred<MediaController>? = null
    private var queueInitJob: Job? = null
    private var isQueuePendingInit: Boolean = false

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

        override fun onRepeatModeChanged(repeatMode: Int) =
            updateRepeatMode(repeatMode = repeatMode.toDomainRepeatMode())
    }

    private val controllerListener = object : MediaController.Listener {
        override fun onExtrasChanged(controller: MediaController, extras: Bundle) =
            updateError(error = extras.toRequestError())

        override fun onDisconnected(controller: MediaController) =
            onControllerDisconnected(controller)
    }

    // --- Connection Management ---

    override fun connect() {
        if (controllerFuture != null) return

        val deferred = CompletableDeferred<MediaController>()
        controllerDeferred = deferred

        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken)
            .setListener(controllerListener)
            .buildAsync()
        controllerFuture = future

        future.addListener(
            { onControllerFutureCompleted(future = future, deferred = deferred) },
            ContextCompat.getMainExecutor(context),
        )
    }

    override fun disconnect() {
        val future = controllerFuture ?: return
        controllerFuture = null
        queueInitJob?.cancel()
        queueInitJob = null
        isQueuePendingInit = false
        controllerDeferred?.cancel()
        controllerDeferred = null

        mediaController?.removeListener(playerListener)
        mediaController = null
        stopPositionUpdates()

        MediaController.releaseFuture(future)
    }

    private fun onControllerFutureCompleted(
        future: ListenableFuture<MediaController>,
        deferred: CompletableDeferred<MediaController>,
    ) {
        if (controllerFuture != future || future.isCancelled) return

        val controller = future.get()
        mediaController = controller
        controller.addListener(playerListener)
        syncStateFromController(controller)
        deferred.complete(controller)
    }

    private fun onControllerDisconnected(controller: MediaController) {
        if (mediaController != controller) return

        controller.removeListener(playerListener)
        mediaController = null
        controllerFuture = null
        controllerDeferred?.cancel()
        controllerDeferred = null
        handlePlayStateChange(isPlaying = false, status = PlaybackStatus.Idle)
    }

    private fun withController(action: MediaController.() -> Unit) {
        scope.launch {
            ensureConnected().await().action()
        }
    }

    private fun ensureConnected(): CompletableDeferred<MediaController> {
        if (controllerFuture == null) connect()
        return checkNotNull(controllerDeferred)
    }

    // --- Playback Commands ---

    override fun pause() = withController { pause() }

    override fun resume() = withController {
        if (mediaItemCount == 0 && currentQueue.isNotEmpty()) {
            restoreQueueAndPlay()
            return@withController
        }
        when (playbackState) {
            Player.STATE_ENDED -> seekTo(0, 0L)
            Player.STATE_IDLE -> prepare()
        }
        play()
    }

    override fun getCurrentPositionMs(): Long =
        mediaController?.currentPosition ?: 0L

    override fun seekTo(positionMs: Long) {
        val pos = positionMs.coerceAt0()
        updatePosition(positionMs = pos)
        withController { seekTo(pos) }
    }

    override fun skipToNext() = withController {
        if (hasNextMediaItem()) seekToNextMediaItem()
    }

    override fun skipToPrevious() = withController {
        when {
            currentPosition > SEEK_TO_PREVIOUS_THRESHOLD_MS -> seekTo(0L)
            hasPreviousMediaItem() -> seekToPreviousMediaItem()
            else -> seekTo(0L)
        }
    }

    override fun toggleRepeatMode() = withController {
        repeatMode = repeatMode.toDomainRepeatMode().next().toExoRepeatMode()
    }

    // --- Queue Commands ---

    override fun onTrackAdded(track: Track, insertIndex: Int) = withController {
        addMediaItem(insertIndex, track.toMediaItem())
        if (playbackState == Player.STATE_ENDED) {
            seekToDefaultPosition(insertIndex)
            play()
        }
    }

    override fun onQueueReordered() {
        val queueSnapshot = currentQueue
        val trackIndexSnapshot = currentTrackIndex
        withController {
            replaceSurroundingMediaItems(
                queue = queueSnapshot,
                currentIndex = trackIndexSnapshot,
            )
        }
    }

    override fun onQueueItemMoved(fromIndex: Int, toIndex: Int) {
        val queueSnapshot = currentQueue
        val trackIndexSnapshot = currentTrackIndex
        withController {
            if (fromIndex in 0 until mediaItemCount && toIndex in 0 until mediaItemCount) {
                moveMediaItem(fromIndex, toIndex)
            } else if (mediaItemCount > 0) {
                replaceSurroundingMediaItems(
                    queue = queueSnapshot,
                    currentIndex = trackIndexSnapshot,
                )
            }
        }
    }

    override fun clearQueue() {
        queueInitJob?.cancel()
        queueInitJob = null
        isQueuePendingInit = false
        super.clearQueue()
        if (controllerFuture != null) {
            withController {
                if (currentQueue.isEmpty()) {
                    stop()
                    clearMediaItems()
                }
            }
        }
    }

    override fun initializeQueue(tracks: List<Track>, startIndex: Int) {
        val activeTrack = tracks.getOrNull(startIndex)
        isQueuePendingInit = true

        reduce {
            copy(
                currentTrack = activeTrack.toPlaybackTrack(status = PlaybackStatus.Playing),
                queue = tracks,
                progress = activeTrack.toProgress(positionMs = 0L),
                error = null,
            )
        }

        applyQueueToController(tracks = tracks, startIndex = startIndex)
    }

    private fun applyQueueToController(tracks: List<Track>, startIndex: Int) {
        queueInitJob?.cancel()
        queueInitJob = scope.launch {
            val controller = ensureConnected().await()
            isQueuePendingInit = false
            controller.setMediaItems(tracks.map { it.toMediaItem() }, startIndex, 0L)
            controller.prepare()
            controller.play()
        }
    }

    private fun MediaController.restoreQueueAndPlay() {
        val startIndex = currentTrackIndex.coerceIn(0, currentQueue.lastIndex)
        setMediaItems(currentQueue.map { it.toMediaItem() }, startIndex, 0L)
        prepare()
        play()
    }

    private fun MediaController.replaceSurroundingMediaItems(
        queue: List<Track>,
        currentIndex: Int,
    ) {
        val activePlayerIndex = currentMediaItemIndex
        if (mediaItemCount == 0 || activePlayerIndex !in 0 until mediaItemCount) return

        val itemsBefore = queue
            .subList(0, currentIndex)
            .map { it.toMediaItem() }
        val itemsAfter = queue
            .subList(currentIndex + 1, queue.size)
            .map { it.toMediaItem() }

        replaceMediaItems(activePlayerIndex + 1, mediaItemCount, itemsAfter)
        replaceMediaItems(0, activePlayerIndex, itemsBefore)
    }

    // --- State Sync & Event Updates ---

    private fun syncStateFromController(controller: MediaController) {
        updateError(error = controller.sessionExtras.toRequestError())
        updateRepeatMode(repeatMode = controller.repeatMode.toDomainRepeatMode())
        if (!isQueuePendingInit) {
            updatePlaybackStatus(controller)
        }
    }

    private fun updateTrackAndPosition() {
        val controller = mediaController ?: return
        syncCurrentTrackIndex(controller)
        val activeTrack = currentQueue.getOrNull(currentTrackIndex)
        val positionMs = getCurrentPositionMs().coerceAt0()

        reduce {
            copy(
                currentTrack = activeTrack.toPlaybackTrack(status = controller.resolvePlaybackStatus()),
                progress = activeTrack.toProgress(positionMs = positionMs),
            )
        }
    }

    private fun updatePlaybackStatus(controller: MediaController? = mediaController) {
        val activeController = controller ?: return
        syncCurrentTrackIndex(activeController)
        handlePlayStateChange(
            isPlaying = activeController.isPlaying,
            status = activeController.resolvePlaybackStatus(),
        )
    }

    private fun syncCurrentTrackIndex(controller: MediaController) {
        if (controller.mediaItemCount > 0) {
            currentTrackIndex = controller.currentMediaItemIndex
        }
    }

    private fun resolvePlaybackStatus(): PlaybackStatus =
        mediaController?.resolvePlaybackStatus() ?: PlaybackStatus.Idle

    private fun MediaController.resolvePlaybackStatus(): PlaybackStatus = when {
        playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED -> PlaybackStatus.Idle
        playWhenReady -> PlaybackStatus.Playing
        else -> PlaybackStatus.Stopped
    }

    // --- Mappers ---

    private fun Track.toMediaItem(): MediaItem {
        val trackUri = PlaybackSessionContract.trackUriString(urn).toUri()
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(user?.name ?: context.getString(R.string.unknown_artist_label))
            .setArtworkUri(
                (highResArtworkUrl ?: artworkUrl)
                    ?.takeIf { it.isNotBlank() }
                    ?.toUri()
            )
            .build()

        val requestMetadata = MediaItem.RequestMetadata.Builder()
            .setMediaUri(trackUri)
            .build()

        return MediaItem.Builder()
            .setMediaId(urn)
            .setUri(trackUri)
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .setMediaMetadata(metadata)
            .setRequestMetadata(requestMetadata)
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
