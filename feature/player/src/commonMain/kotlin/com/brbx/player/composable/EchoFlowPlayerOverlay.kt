package com.brbx.player.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.design_system.theme.mMotion
import com.brbx.player.model.ControlState
import com.brbx.player.model.PlayerTrack
import com.brbx.player.view_model.PlayerViewModel

@Stable
private class Ref<T>(var value: T)

@Composable
fun EchoFlowPlayerOverlay(
    playerViewModel: PlayerViewModel,
    playerSheetState: PlayerSheetState,
    collapsedBottomOffsetPx: () -> Int,
) {
    val currentTrackState = playerViewModel.currentTrack.collectAsStateWithLifecycle(null)

    val isTrackVisible by remember {
        derivedStateOf { currentTrackState.value != null }
    }

    AnimatedVisibility(
        visible = isTrackVisible,
        enter = fadeIn(mMotion.nonSpatialFastSpec()) +
                slideInVertically(mMotion.snappyEffectSpec()),
        exit = fadeOut(mMotion.nonSpatialFastSpec()) +
                slideOutVertically(mMotion.snappyEffectSpec()),
    ) {
        val lastTrackRef = remember { Ref(currentTrackState.value) }

        val trackProvider = remember {
            {
                val current = currentTrackState.value
                if (current != null) {
                    lastTrackRef.value = current
                    current
                } else {
                    requireNotNull(lastTrackRef.value)
                }
            }
        }

        if (currentTrackState.value == null && lastTrackRef.value == null) {
            return@AnimatedVisibility
        }

        ActiveExpandablePlayer(
            trackProvider = trackProvider,
            playerViewModel = playerViewModel,
            playerSheetState = playerSheetState,
            collapsedBottomOffsetPx = collapsedBottomOffsetPx,
        )
    }
}

@Composable
private fun ActiveExpandablePlayer(
    trackProvider: () -> PlayerTrack,
    playerViewModel: PlayerViewModel,
    playerSheetState: PlayerSheetState,
    collapsedBottomOffsetPx: () -> Int,
) {
    val controlsState = playerViewModel.controls.collectAsStateWithLifecycle(
        initialValue = ControlState(),
    )
    val durationFormattedState = playerViewModel.durationFormatted.collectAsStateWithLifecycle(
        initialValue = "",
    )
    val progressState = playerViewModel.progress.collectAsStateWithLifecycle(
        initialValue = null,
    )

    val isExpandedVisible = remember(playerSheetState) {
        derivedStateOf { playerSheetState.progress > 0.001f }
    }

    val lastProgress = remember { mutableFloatStateOf(0f) }
    val lastTime = remember { mutableStateOf("") }
    ExpandablePlayer(
        state = playerSheetState,
        trackProvider = trackProvider,
        controlsProvider = { controlsState.value },
        durationFormattedProvider = { durationFormattedState.value },
        dispatchIntent = playerViewModel::dispatchIntent,
        collapsedBottomOffsetPx = collapsedBottomOffsetPx,
        progressProvider = {
            cacheWhen(isExpandedVisible.value, lastProgress) {
                progressState.value?.progressFraction
            }
        },
        currentTimeProvider = {
            cacheWhen(isExpandedVisible.value, lastTime) {
                progressState.value?.currentTimeFormatted
            }
        },
    )
}

private inline fun <T> cacheWhen(
    condition: Boolean,
    state: MutableState<T>,
    provider: () -> T?
): T {
    val value = provider()
    if (condition && value != null) {
        state.value = value
    }
    return state.value
}