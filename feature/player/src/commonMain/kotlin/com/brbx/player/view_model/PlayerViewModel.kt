package com.brbx.player.view_model

import androidx.compose.runtime.Stable
import com.brbx.feature_common.view_model.EchoFlowViewModel
import com.brbx.feature_common.view_model.injectDelegate
import com.brbx.feature_common.view_model.selectFlow
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.UiPlayerState

@Stable
class PlayerViewModel : EchoFlowViewModel<UiPlayerState, PlayerIntent, Unit>(
    initialState = UiPlayerState(),
) {
    private val playbackController by injectDelegate<PlaybackController>()
    private val seekController by injectDelegate<SeekController>()
    private val controlsController by injectDelegate<ControlsController>()
    private val playerStateObserver by injectDelegate<PlayerStateObserver>()
    private val commentsDelegate by injectDelegate<CommentsDelegate>()
    private val lyricsDelegate by injectDelegate<TrackLyricsDelegate>()
    private val queueController by injectDelegate<QueueController>()

    init {
        playerStateObserver
        commentsDelegate
        lyricsDelegate
    }

    val currentTrack = selectFlow { it.currentTrack }
    val currentTrackUrn = selectFlow { it.currentTrackUrn }
    val isCurrentTrackPlaying = selectFlow { it.isPlaying }
    val queue = selectFlow { it.queue }

    val controls = selectFlow { it.controls }

    val progress = selectFlow { it.progress }
    val durationFormatted = selectFlow { it.progress.durationFormatted }

    val activeComment = selectFlow { it.comments.activeComment }
    val isCommentsSheetVisible = selectFlow { it.comments.isCommentsSheetVisible }
    val hasPostCommentError = selectFlow { it.comments.hasPostCommentError }
    val commentsPagination = selectFlow { it.comments.pagination }

    val lyrics = selectFlow { it.lyricsState.lyrics }
    val currentLyricLineIndex = selectFlow { it.lyricsState.currentLineIndex }
    val isLyricsSheetVisible = selectFlow { it.lyricsState.isLyricsSheetVisible }

    override fun dispatchIntent(intent: PlayerIntent) =
        when (intent) {
            is PlayerIntent.TogglePlayback -> playbackController(intent)
            is PlayerIntent.Seek -> seekController(intent)
            is PlayerIntent.Controls -> controlsController(intent)
            is PlayerIntent.Comments -> commentsDelegate(intent)
            is PlayerIntent.Lyrics -> lyricsDelegate(intent)
            is PlayerIntent.MoveTrack -> queueController(intent)
        }
}
