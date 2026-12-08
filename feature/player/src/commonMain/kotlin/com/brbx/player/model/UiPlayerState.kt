package com.brbx.player.model

import androidx.compose.runtime.Immutable
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.model.UiUser
import com.brbx.feature_common.utils.CommonText
import com.brbx.player.view_model.NoActiveLineIndex
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class UiPlayerState(
    val currentTrack: PlayerTrack? = null,
    val queue: ImmutableList<Track> = persistentListOf(),
    val progress: PlaybackProgress = PlaybackProgress(),
    val controls: ControlsState = ControlsState(),
    val comments: CommentsState = CommentsState(),
    val lyricsState: TrackLyricsState = TrackLyricsState(),
) {
    val currentTrackUrn: String?
        get() = currentTrack?.urn

    val isPlaying: Boolean
        get() = currentTrack?.status?.isPlaying() == true

    fun updateControls(block: ControlsState.() -> ControlsState): UiPlayerState =
        copy(controls = controls.block())

    fun updateComments(block: CommentsState.() -> CommentsState): UiPlayerState =
        copy(comments = comments.block())

    fun updateProgress(block: PlaybackProgress.() -> PlaybackProgress): UiPlayerState =
        copy(progress = progress.block())

    fun updateLyrics(block: TrackLyricsState.() -> TrackLyricsState): UiPlayerState =
        copy(lyricsState = lyricsState.block())
}

@Immutable
data class ControlsState(
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val likeState: LikeState = LikeState.Loading,
)

enum class LikeState {
    Loading, NotLiked, Liked, Error,
}

@Immutable
data class PlayerTrack(
    val urn: String,
    val poster: String?,
    val title: String,
    val author: CommonText,
    val status: PlaybackStatus,
)

@Immutable
data class PlaybackProgress(
    val durationMs: Long = 0L,
    val currentPositionMs: Long = 0L,
    val currentTimeFormatted: String = 0L.formatDuration(),
    val durationFormatted: String = 0L.formatDuration(),
    val progressFraction: Float = 0f,
    val isSeeking: Boolean = false,
    val currentSeekingProgressMs: Long? = null,
) {
    val effectivePositionMs: Long
        get() = currentSeekingProgressMs ?: currentPositionMs
}

@Immutable
data class CommentsState(
    val activeComment: UiComment? = null,
    val pagination: UiPaginationState<UiComment> = UiPaginationState(isLoading = false),
    val isCommentsSheetVisible: Boolean = false,
    val hasPostCommentError: Boolean = false,
)

@Immutable
data class UiComment(
    val urn: String,
    val body: String,
    val timestamp: String,
    val user: UiUser,
    val replies: ImmutableList<UiComment> = persistentListOf(),
)

@Immutable
data class TrackLyricsState(
    val lyrics: UiTrackLyrics = UiTrackLyrics.Loading,
    val currentLineIndex: Int? = NoActiveLineIndex,
    val isLyricsSheetVisible: Boolean = false,
)

@Immutable
sealed interface UiTrackLyrics {
    data object TrackNotSelected : UiTrackLyrics

    data object Error : UiTrackLyrics

    data object Loading : UiTrackLyrics

    data object Instrumental : UiTrackLyrics

    data object NotFound : UiTrackLyrics

    @Immutable
    @JvmInline
    value class Plain(val text: String) : UiTrackLyrics

    @Immutable
    @JvmInline
    value class Synced(val lines: ImmutableList<UiLyricLine>) : UiTrackLyrics
}

@Immutable
data class UiLyricLine(
    val startTimeMs: Long,
    val endTimeMs: Long,
    val text: String,
)