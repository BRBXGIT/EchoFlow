package com.brbx.common_app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.common_app.composable.NavSuite
import com.brbx.common_app.model.AppEffect
import com.brbx.common_app.view_model.AppViewModel
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackIsPlaying
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackUrn
import com.brbx.design_system.components.di.LocalCurrentUserUrn
import com.brbx.domain.model.enums.UserAuthState
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.home.HomeRoute
import com.brbx.navigation.EchoFlowNavGraph
import com.brbx.navigation.LocalNavigator
import com.brbx.navigation.Navigator
import com.brbx.navigation.rememberNavigator
import com.brbx.onboarding.OnboardingRoute
import com.brbx.player.composable.EchoFlowPlayerOverlay
import com.brbx.player.composable.rememberPlayerSheetState
import com.brbx.player.view_model.PlayerViewModel
import kotlinx.coroutines.flow.SharedFlow
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun EchoFlowApp(deeplink: String?) {
    val appViewModel = koinViewModel<AppViewModel>()
    val authState by appViewModel.authState.collectAsStateWithLifecycle(initialValue = null)
    val serializers by appViewModel.serializers.collectAsStateWithLifecycle(initialValue = null)
    val startKey = authState?.let {
        if (it == UserAuthState.Unauthorized) OnboardingRoute(deeplink) else HomeRoute
    } ?: return
    val navSerializers = serializers ?: return

    val playerViewModel = koinViewModel<PlayerViewModel>()
    val playerSheetState = rememberPlayerSheetState()

    val navigator = rememberNavigator(
        serializers = navSerializers,
        startKey = startKey,
    )

    HandleAppEffects(appViewModel.screenEffects, navigator)
    HandleEchoFlowEffects(appViewModel.effects, navigator = navigator)

    CurrentUserProvider(appViewModel) {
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
}

@Composable
private fun CurrentUserProvider(
    appViewModel: AppViewModel,
    content: @Composable () -> Unit,
) {
    val currentUserUrn by appViewModel.currentUserUrn.collectAsStateWithLifecycle(
        initialValue = null,
    )
    CompositionLocalProvider(
        LocalCurrentUserUrn provides currentUserUrn,
        content = content,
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