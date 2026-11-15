package com.brbx.common_app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.common_app.composable.NavSuite
import com.brbx.common_app.model.AppEffect
import com.brbx.common_app.view_model.AppViewModel
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackIsPlaying
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackUrn
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.navigation.EchoFlowNavGraph
import com.brbx.navigation.LocalNavigator
import com.brbx.navigation.Navigator
import com.brbx.navigation.rememberNavigator
import com.brbx.player.composable.EchoFlowPlayerOverlay
import com.brbx.player.composable.rememberPlayerSheetState
import com.brbx.player.view_model.PlayerViewModel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.serialization.modules.SerializersModule
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel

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
private fun EchoFlowNavContent(
    navigator: Navigator,
    playerViewModel: PlayerViewModel,
) {
    val currentTrackUrn by playerViewModel.currentTrackUrn.collectAsStateWithLifecycle(
        initialValue = null,
    )
    val isPlaying by playerViewModel.isCurrentTrackPlaying.collectAsStateWithLifecycle(
        initialValue = null,
    )

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalCurrentPlayingTrackUrn provides currentTrackUrn,
        LocalCurrentPlayingTrackIsPlaying provides isPlaying,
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