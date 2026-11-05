package com.brbx.player.view_model

import com.brbx.domain.model.PlayerState
import com.brbx.domain.model.common.Track
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.feature_common.utils.asCommonText
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.player.model.PlaybackProgress
import com.brbx.player.model.PlayerTrack
import com.brbx.player.model.formatDuration
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.unknown_artist_label
import kotlinx.collections.immutable.toPersistentList

internal interface PlayerStateObserver : PlayerMviDelegate

internal class PlayerStateObserverImpl(
    override val mviScope: PlayerMviScope,
    private val getPlayerStateUseCase: GetPlayerStateUseCase,
) : PlayerStateObserver {

    init {
        observePlayerState()
    }

    private fun observePlayerState() =
        getPlayerStateUseCase().bindLatest { playerState ->
            copy(
                currentTrack = playerState.currentTrack?.toUi(),
                progress = playerState.toProgress(),
                queue = playerState.queue.toPersistentList(),
                status = playerState.status,
                isFavorite = false, // TODO Add real favorites logic
            )
        }

    private fun Track.toUi() =
        PlayerTrack(
            id = id,
            poster = highResArtworkUrl,
            title = title,
            author = user?.name?.asCommonText() ?: DesignComponentsRes.string.unknown_artist_label.asCommonText(),
        )

    private fun PlayerState.toProgress(): PlaybackProgress {
        val track = currentTrack ?: return PlaybackProgress()
        val durationMs = track.duration?.coerceAtLeast(0L) ?: 0L
        val positionMs = currentPositionMs.coerceIn(0L, if (durationMs > 0L) durationMs else 0L)
        val fraction = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        return PlaybackProgress(
            currentTimeFormatted = positionMs.formatDuration(),
            durationMs = durationMs,
            durationFormatted = durationMs.formatDuration(),
            progressFraction = fraction,
        )
    }
}
