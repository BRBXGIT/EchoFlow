package com.brbx.player.model

import androidx.compose.runtime.Immutable
import com.brbx.design_system.components.components.TrackItem
import com.brbx.domain.model.Comment
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.feature_common.model.UiUser
import com.brbx.feature_common.utils.CommonText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class UiPlayerState(
    val currentTrack: PlayerTrack? = null,
    val queue: ImmutableList<Track> = persistentListOf(),
    val progress: PlaybackProgress? = PlaybackProgress(),
    val controls: ControlState = ControlState(),
    val comments: CommentsState = CommentsState(),
) {
    fun updateControls(block: ControlState.() -> ControlState, ): UiPlayerState =
        copy(controls = controls.block())
}

@Immutable
data class ControlState(
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val likeState: LikeState = LikeState.Loading,
)

enum class LikeState {
    Loading, NotLiked, Liked, Exception,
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
    val currentTimeFormatted: String = 0L.formatDuration(),
    val durationMs: Long = 0L,
    val durationFormatted: String = 0L.formatDuration(),
    val progressFraction: Float = 0f,
)

@Immutable
data class CommentsState(
    val latestComments: ImmutableList<UiComment> = persistentListOf(),
    val fullComments: UiPaginationState<UiComment> = UiPaginationState(isLoading = true)
)

@Immutable
data class UiComment(
    val body: String,
    val timestamp: String,
    val user: UiUser,
)