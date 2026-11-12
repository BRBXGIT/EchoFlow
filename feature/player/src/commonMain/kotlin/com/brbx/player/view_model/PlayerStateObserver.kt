package com.brbx.player.view_model

import com.brbx.domain.model.PlayerState
import com.brbx.domain.model.common.Track
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.feature_common.utils.asCommonText
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.player.model.ControlState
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
        getPlayerStateUseCase() bindLatest { playerState ->
            val domainTrack = playerState.currentTrack
            val previousTrack = currentTrack
            val isSameTrack = domainTrack != null && domainTrack.urn == previousTrack?.urn

            val uiTrack = when {
                domainTrack == null -> null
                !isSameTrack -> domainTrack.toUi(status = playerState.status)
                previousTrack.status != playerState.status -> previousTrack.copy(status = playerState.status)
                else -> previousTrack
            }

            val updatedState = copy(
                currentTrack = uiTrack,
                progress = playerState.toProgress(previousProgress = progress),
                queue = playerState.queue.toPersistentList(),
                controls = playerState.toControls(),
            )

            if (isSameTrack) {
                updatedState
            } else {
                updatedState.updateControls { copy(isFavorite = false) } // TODO Add real favorites logic
            }
        }

    private fun Track.toUi(status: PlaybackStatus) =
        PlayerTrack(
            urn = urn,
            poster = highResArtworkUrl,
            title = title,
            author = user?.name?.asCommonText()
                ?: DesignComponentsRes.string.unknown_artist_label.asCommonText(),
            status = status,
        )

    private fun PlayerState.toProgress(previousProgress: PlaybackProgress?): PlaybackProgress {
        val track = currentTrack ?: return PlaybackProgress()
        val durationMs = track.duration?.coerceAtLeast(0L) ?: 0L
        val positionMs = currentPositionMs.coerceIn(0L, if (durationMs > 0L) durationMs else 0L)
        val fraction = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val durationFormatted = if (durationMs == previousProgress?.durationMs && durationMs > 0L) {
            previousProgress.durationFormatted
        } else {
            durationMs.formatDuration()
        }
        return PlaybackProgress(
            currentTimeFormatted = positionMs.formatDuration(),
            durationMs = durationMs,
            durationFormatted = durationFormatted,
            progressFraction = fraction,
        )
    }

    private fun PlayerState.toControls(): ControlState =
        ControlState(
            isShuffleEnabled = false, // TODO
            repeatMode = repeatMode,
            isFavorite = false, // TODO
        )
}