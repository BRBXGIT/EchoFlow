package com.brbx.player.view_model

import com.brbx.domain.model.PlaybackTrack
import com.brbx.domain.model.PlayerControls
import com.brbx.domain.model.PlayerProgress
import com.brbx.domain.model.common.fold
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.domain.use_case.IsTrackLikedUseCase
import com.brbx.feature_common.utils.asCommonText
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.mvi_core.helpers.launchAction
import com.brbx.mvi_core.helpers.stateFlow
import com.brbx.player.model.ControlState
import com.brbx.player.model.LikeState
import com.brbx.player.model.PlaybackProgress
import com.brbx.player.model.PlayerTrack
import com.brbx.player.model.formatDuration
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.unknown_artist_label
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collectLatest

internal interface PlayerStateObserver : PlayerMviDelegate

internal class PlayerStateObserverImpl(
    override val mviScope: PlayerMviScope,
    private val getPlayerStateUseCase: GetPlayerStateUseCase,
    private val isTrackLikedUseCase: IsTrackLikedUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : PlayerStateObserver {

    init {
        observePlayerState()
        observeIsLiked()
    }

    private fun observePlayerState() =
        getPlayerStateUseCase() bindLatest { playerState ->
            val domainTrack = playerState.currentTrack
            val previousTrack = currentTrack
            val isSameTrack = domainTrack != null && domainTrack.track.urn == previousTrack?.urn

            val uiTrack = when {
                domainTrack == null -> null
                !isSameTrack -> domainTrack.toUi()
                previousTrack.status != domainTrack.status -> previousTrack.copy(status = domainTrack.status)
                else -> previousTrack
            }

            copy(
                currentTrack = uiTrack,
                progress = playerState.progress.toUi(previousProgress = progress),
                queue = playerState.queue.toPersistentList(),
                controls = playerState.controls.toUi(),
            )
        }

    private fun PlaybackTrack.toUi(): PlayerTrack =
        PlayerTrack(
            urn = track.urn,
            poster = track.highResArtworkUrl,
            title = track.title,
            author = track.user?.name?.asCommonText()
                ?: DesignComponentsRes.string.unknown_artist_label.asCommonText(),
            status = status,
        )

    private fun PlayerProgress.toUi(previousProgress: PlaybackProgress?): PlaybackProgress {
        val safeDurationMs = durationMs.coerceAtLeast(0L)
        val safePositionMs = currentPositionMs.coerceIn(0L, safeDurationMs)
        val fraction = if (safeDurationMs > 0L) {
            (safePositionMs.toFloat() / safeDurationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val durationFormatted = if (safeDurationMs == previousProgress?.durationMs && safeDurationMs > 0L) {
            previousProgress.durationFormatted
        } else {
            safeDurationMs.formatDuration()
        }
        return PlaybackProgress(
            currentTimeFormatted = safePositionMs.formatDuration(),
            durationMs = safeDurationMs,
            durationFormatted = durationFormatted,
            progressFraction = fraction,
        )
    }

    private fun PlayerControls.toUi(): ControlState =
        ControlState(
            isShuffleEnabled = isShuffleEnabled,
            repeatMode = repeatMode,
        )

    private fun observeIsLiked() = launchAction(dispatcherDefault) {
        stateFlow.collectLatest { ui ->
            ui.currentTrack?.let { track ->
                isTrackLikedUseCase(track.urn) bindLatest { result ->
                    result.fold(
                        onException = { updateControls { copy(likeState = LikeState.Exception) } },
                        onSuccess = {
                            val likeState = if (it) LikeState.Liked else LikeState.NotLiked
                            updateControls { copy(likeState = likeState) }
                        },
                    )
                }
            }
        }
    }
}