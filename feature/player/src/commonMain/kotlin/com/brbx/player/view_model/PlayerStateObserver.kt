package com.brbx.player.view_model

import com.brbx.core_common.utils.coerceAt0
import com.brbx.domain.model.PlaybackTrack
import com.brbx.domain.model.PlayerControls
import com.brbx.domain.model.PlayerProgress
import com.brbx.domain.model.common.fold
import com.brbx.domain.use_case.GetPlayerStateUseCase
import com.brbx.domain.use_case.IsTrackLikedUseCase
import com.brbx.feature_common.utils.raw
import com.brbx.feature_common.utils.resource
import com.brbx.mvi_core.helpers.bindLatest
import com.brbx.player.model.formatDuration
import com.brbx.player.model.ControlsState
import com.brbx.player.model.LikeState
import com.brbx.player.model.PlaybackProgress
import com.brbx.player.model.PlayerTrack
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.unknown_artist_label
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

internal interface PlayerStateObserver : PlayerMviDelegate

internal class PlayerStateObserverImpl(
    override val mviScope: PlayerMviScope,
    private val getPlayerStateUseCase: GetPlayerStateUseCase,
    private val isTrackLikedUseCase: IsTrackLikedUseCase,
    private val dispatcherDefault: CoroutineDispatcher,
) : PlayerStateObserver {

    init {
        observePlayerState()
        observeTrackLikeState()
    }

    private fun observePlayerState() =
        getPlayerStateUseCase().bindLatest(dispatcherDefault) { playerState ->
            val domainTrack = playerState.currentTrack
            val previousTrack = currentTrack
            val isSameTrack = domainTrack != null && domainTrack.track.urn == previousTrack?.urn

            val uiTrack = when {
                domainTrack == null -> null
                !isSameTrack -> domainTrack.toUi()
                previousTrack.status != domainTrack.status -> previousTrack.copy(status = domainTrack.status)
                else -> previousTrack
            }

            val resolvedLikeState = when {
                !isSameTrack -> if (domainTrack != null) LikeState.Loading else LikeState.NotLiked
                else -> controls.likeState
            }

            val updatedQueue = if (playerState.queue == queue) {
                queue
            } else {
                playerState.queue.toPersistentList()
            }

            val previousProgress = if (isSameTrack) progress else PlaybackProgress()

            copy(
                currentTrack = uiTrack,
                progress = playerState.progress.toUi(previousProgress = previousProgress),
                queue = updatedQueue,
                controls = playerState.controls.toUi(likeState = resolvedLikeState),
            )
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeTrackLikeState() =
        stateFlowMappedByUrn().flatMapLatest { trackUrn ->
            if (trackUrn == null) {
                flowOf(LikeState.NotLiked)
            } else {
                isTrackLikedUseCase(trackUrn).map { result ->
                    result.fold(
                        onError = { LikeState.Error },
                        onSuccess = { isLiked -> if (isLiked) LikeState.Liked else LikeState.NotLiked },
                    )
                }
            }
        }.bindLatest(dispatcherDefault) { likeState ->
            updateControls { copy(likeState = likeState) }
        }

    private fun PlaybackTrack.toUi(): PlayerTrack =
        PlayerTrack(
            urn = track.urn,
            poster = track.highResArtworkUrl,
            title = track.title,
            author = track.user?.name?.let(::raw)
                ?: resource(DesignComponentsRes.string.unknown_artist_label),
            status = status,
        )

    private fun PlayerProgress.toUi(previousProgress: PlaybackProgress): PlaybackProgress {
        val safeDurationMs = durationMs.coerceAt0()
        val safePositionMs = currentPositionMs.coerceIn(0L, safeDurationMs)

        val isSeeking = previousProgress.isSeeking

        val fraction = if (isSeeking) {
            previousProgress.progressFraction
        } else if (safeDurationMs > 0L) {
            (safePositionMs.toFloat() / safeDurationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        val isSameSecond = safePositionMs / 1_000L == previousProgress.currentPositionMs / 1_000L &&
                previousProgress.currentPositionMs > 0L
        val currentTimeFormatted = when {
            isSeeking -> previousProgress.currentTimeFormatted
            isSameSecond -> previousProgress.currentTimeFormatted
            else -> safePositionMs.formatDuration()
        }

        val isSameDuration = safeDurationMs == previousProgress.durationMs && safeDurationMs > 0L
        val durationFormatted = if (isSameDuration) {
            previousProgress.durationFormatted
        } else {
            safeDurationMs.formatDuration()
        }

        return PlaybackProgress(
            currentPositionMs = if (isSeeking) previousProgress.currentPositionMs else safePositionMs,
            currentTimeFormatted = currentTimeFormatted,
            durationMs = safeDurationMs,
            durationFormatted = durationFormatted,
            progressFraction = fraction,
            isSeeking = isSeeking,
            currentSeekingProgressMs = if (isSeeking) previousProgress.currentSeekingProgressMs else null,
        )
    }

    private fun PlayerControls.toUi(likeState: LikeState): ControlsState =
        ControlsState(
            isShuffleEnabled = isShuffleEnabled,
            repeatMode = repeatMode,
            likeState = likeState,
        )
}