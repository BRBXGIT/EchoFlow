package com.brbx.common_app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.common_app.composable.NavSuite
import com.brbx.common_app.model.AppEffect
import com.brbx.common_app.view_model.AppViewModel
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackId
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackPaused
import com.brbx.design_system.theme.mMotion
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.navigation.EchoFlowNavGraph
import com.brbx.navigation.LocalNavigator
import com.brbx.navigation.Navigator
import com.brbx.navigation.rememberNavigator
import com.brbx.player.composable.ExpandablePlayer
import com.brbx.player.composable.PlayerSheetState
import com.brbx.player.composable.rememberPlayerSheetState
import com.brbx.player.model.ControlState
import com.brbx.player.model.PlayerTrack
import com.brbx.player.view_model.PlayerViewModel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.serialization.modules.SerializersModule
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel

private class LastTrackHolder(var value: PlayerTrack? = null)

@Composable
fun EchoFlowApp(deeplink: String?) {
    val appViewModel = koinViewModel<AppViewModel>()
    val appState by appViewModel.state.collectAsStateWithLifecycle()
    val startKey = appState.startKey(deeplink) ?: return

    val playerViewModel = koinViewModel<PlayerViewModel>()
    val playerSheetState = rememberPlayerSheetState()

    val navigator = rememberNavigator(
        serializers = rememberSerializers(),
        startKey = startKey,
    )

    HandleAppEffects(appViewModel.screenEffects, navigator)
    HandleEchoFlowEffects(appViewModel.effects, navigator = navigator)

    NavSuite(
        navigator = navigator,
        playerState = playerSheetState,
        player = { collapsedBottomOffsetPx ->
            EchoFlowPlayerOverlay(
                playerViewModel = playerViewModel,
                playerSheetState = playerSheetState,
                collapsedBottomOffsetPx = collapsedBottomOffsetPx,
            )
        },
        content = {
            EchoFlowNavContent(
                navigator = navigator,
                playerViewModel = playerViewModel,
            )
        },
    )
}

@Composable
private fun EchoFlowPlayerOverlay(
    playerViewModel: PlayerViewModel,
    playerSheetState: PlayerSheetState,
    collapsedBottomOffsetPx: () -> Int,
) {
    val currentTrackState = playerViewModel.currentTrack.collectAsStateWithLifecycle(
        initialValue = null,
    )
    val lastTrackHolder = remember { LastTrackHolder() }

    val isTrackVisible by remember(currentTrackState, lastTrackHolder) {
        derivedStateOf {
            val track = currentTrackState.value
            if (track != null) {
                lastTrackHolder.value = track
            }
            track != null
        }
    }

    AnimatedVisibility(
        visible = isTrackVisible,
        enter = fadeIn(mMotion.nonSpatialFastSpec()) +
                slideInVertically(mMotion.fastSpatialSpec()),
        exit = fadeOut(mMotion.nonSpatialFastSpec()) +
                slideOutVertically(mMotion.fastSpatialSpec()),
    ) {
        if (currentTrackState.value == null && lastTrackHolder.value == null) {
            return@AnimatedVisibility
        }

        val trackProvider = remember(currentTrackState, lastTrackHolder) {
            {
                currentTrackState.value?.also { lastTrackHolder.value = it }
                    ?: requireNotNull(lastTrackHolder.value)
            }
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
    val controlsState: State<ControlState> = playerViewModel.controls.collectAsStateWithLifecycle(
        initialValue = ControlState(),
    )
    val durationFormattedState: State<String> = playerViewModel.durationFormatted.collectAsStateWithLifecycle(
        initialValue = "",
    )
    val progressState = playerViewModel.progress.collectAsStateWithLifecycle(
        initialValue = null,
    )

    val isExpandedVisible by remember(playerSheetState) {
        derivedStateOf { playerSheetState.progress > 0.001f }
    }

    val controlsProvider = remember(controlsState) {
        { controlsState.value }
    }

    val durationFormattedProvider = remember(durationFormattedState) {
        { durationFormattedState.value }
    }

    val progressProvider = remember(progressState, playerSheetState) {
        {
            if (isExpandedVisible) progressState.value?.progressFraction ?: 0f else 0f
        }
    }

    val currentTimeProvider = remember(progressState, playerSheetState) {
        {
            if (isExpandedVisible) progressState.value?.currentTimeFormatted.orEmpty() else ""
        }
    }

    val dispatchIntent = remember(playerViewModel) {
        playerViewModel::dispatchIntent
    }

    ExpandablePlayer(
        state = playerSheetState,
        trackProvider = trackProvider,
        controlsProvider = controlsProvider,
        durationFormattedProvider = durationFormattedProvider,
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        dispatchIntent = dispatchIntent,
        collapsedBottomOffsetPx = collapsedBottomOffsetPx,
    )
}

@Composable
private fun EchoFlowNavContent(
    navigator: Navigator,
    playerViewModel: PlayerViewModel,
) {
    val currentTrackId by playerViewModel.currentTrackId.collectAsStateWithLifecycle(
        initialValue = null,
    )
    val isPlaying by playerViewModel.isCurrentTrackPlaying.collectAsStateWithLifecycle(
        initialValue = null,
    )

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalCurrentPlayingTrackId provides currentTrackId,
        LocalCurrentPlayingTrackPaused provides isPlaying,
    ) {
        EchoFlowNavGraph()
    }
}

@Composable
private fun HandleAppEffects(
    effects: SharedFlow<AppEffect>,
    navigator: Navigator,
) =
    LaunchedEffect(key1 = effects) {
        effects.collect { effect ->
            when (effect) {
                AppEffect.RemoveAllKeysExceptCurrent -> navigator.removeAllExceptCurrent()
            }
        }
    }

@Composable
private fun rememberSerializers(): SerializersModule {
    val serializers = getKoin().getAll<SerializersModule>() // TODO Maybe move logic with TopLevelDestinations here
    return remember(key1 = serializers) {
        SerializersModule {
            serializers.forEach { include(module = it) }
        }
    }
}