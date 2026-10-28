package com.brbx.player.model

import androidx.compose.runtime.Immutable
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.utils.CommonText
import com.brbx.feature_common.utils.asCommonText
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.unknown_artist_label
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class UiPlayerState(
    val currentTrack: Track? = null,
    val currentPositionMs: Long = 0L,
    val queue: ImmutableList<Track> = persistentListOf(),
    val status: PlaybackStatus = PlaybackStatus.Idle,
)

@Immutable
data class PlayerTrack(
    val poster: String?,
    val title: String,
    val author: CommonText,
)

internal fun Track.toUi() =
    PlayerTrack(
        poster = highResArtworkUrl,
        title = title,
        author = user?.name?.asCommonText() ?: DesignComponentsRes.string.unknown_artist_label.asCommonText(),
    )