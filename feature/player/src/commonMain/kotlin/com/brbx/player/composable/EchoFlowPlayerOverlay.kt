package com.brbx.player.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.theme.mMotion
import com.brbx.feature_common.model.UiPaginationState
import com.brbx.player.model.ControlsState
import com.brbx.player.model.PlayerTrack
import com.brbx.player.model.UiComment
import com.brbx.player.model.UiTrackLyrics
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

    val isTrackVisible by rememberDerivedStateOf { currentTrackState.value != null }

    AnimatedVisibility(
        visible = isTrackVisible,
        enter = fadeIn(mMotion.nonSpatialFastSpec()),
        exit = fadeOut(mMotion.nonSpatialFastSpec()),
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
    val dispatchIntent = playerViewModel::dispatchIntent

    val commentsPagination = playerViewModel.commentsPagination.collectAsStateWithLifecycle(initialValue = UiPaginationState())
    val hasPostCommentError = playerViewModel.hasPostCommentError.collectAsStateWithLifecycle(initialValue = false)
    val isCommentsVisible = playerViewModel.isCommentsSheetVisible.collectAsStateWithLifecycle(initialValue = false)
    CommentsSheet(
        hasPostErrorProvider = { hasPostCommentError.value },
        paginationStateProvider = { commentsPagination.value },
        isVisibleProvider = { isCommentsVisible.value },
        dispatchIntent = dispatchIntent,
    )

    val lyrics = playerViewModel.lyrics.collectAsStateWithLifecycle(initialValue = UiTrackLyrics.Loading)
    val currentLyricLineIndex = playerViewModel.currentLyricLineIndex.collectAsStateWithLifecycle(initialValue = -1)
    val isLyricsVisible = playerViewModel.isLyricsSheetVisible.collectAsStateWithLifecycle(initialValue = false)
    LyricsSheet(
        isVisibleProvider = { isLyricsVisible.value },
        lyricsProvider = { lyrics.value },
        currentLineIndexProvider = { currentLyricLineIndex.value },
        dispatchIntent = dispatchIntent,
    )

    val controlsState = playerViewModel.controls.collectAsStateWithLifecycle(initialValue = ControlsState())
    val durationFormattedState = playerViewModel.durationFormatted.collectAsStateWithLifecycle(initialValue = "")
    val progressState = playerViewModel.progress.collectAsStateWithLifecycle(initialValue = null)
    val activeComment = playerViewModel.activeComment.collectAsStateWithLifecycle(initialValue = null)
    val isExpandedVisible = rememberDerivedStateOf(playerSheetState) {
        playerSheetState.progress > 0.001f
    }

    val lastProgress = remember { Ref(0f) }
    val lastTime = remember { Ref("") }
    val lastComment = remember { Ref<UiComment?>(null) }
    ExpandablePlayer(
        state = playerSheetState,
        trackProvider = trackProvider,
        controlsProvider = { controlsState.value },
        durationFormattedProvider = { durationFormattedState.value },
        dispatchIntent = dispatchIntent,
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
        activeCommentProvider = {
            if (isExpandedVisible.value) {
                val current = activeComment.value
                lastComment.value = current
                current
            } else {
                lastComment.value
            }
        },
    )
}

private inline fun <T> cacheWhen(
    condition: Boolean,
    ref: Ref<T>,
    provider: () -> T?,
): T {
    if (condition) {
        val value = provider()
        if (value != null) {
            ref.value = value
        }
    }
    return ref.value
}