package com.brbx.player.model

import androidx.compose.runtime.Immutable
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.utils.CommonText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.toDuration

@Immutable
data class UiPlayerState(
    val currentTrack: PlayerTrack? = null,
    val progress: PlaybackProgress? = PlaybackProgress(),
    val queue: ImmutableList<Track> = persistentListOf(),
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val isShuffleEnabled: Boolean = false,
    val isRepeatEnabled: Boolean = false,
    val isFavorite: Boolean = false,
)

@Immutable
data class PlayerTrack(
    val id: Long = 0L,
    val poster: String?,
    val title: String,
    val author: CommonText,
)

@Immutable
data class PlaybackProgress(
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val durationFormatted: String = 0L.formatDuration(),
    val progressFraction: Float = 0f,
)