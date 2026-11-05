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
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackId
import com.brbx.design_system.components.di.LocalCurrentPlayingTrackPaused
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.feature_common.utils.raw
import com.brbx.navigation.EchoFlowNavGraph
import com.brbx.navigation.LocalNavigator
import com.brbx.navigation.Navigator
import com.brbx.navigation.rememberNavigator
import com.brbx.player.composable.ExpandablePlayer
import com.brbx.player.composable.rememberPlayerSheetState
import com.brbx.player.model.PlayerTrack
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

    val navigator = rememberNavigator(
        serializers = rememberSerializers(),
        startKey = startKey,
    )

    HandleAppEffects(appViewModel.screenEffects, navigator)
    HandleEchoFlowEffects(appViewModel.effects, navigator = navigator)

    val playerSheetState = rememberPlayerSheetState()
    NavSuite(
        navigator = navigator,
        playerState = playerSheetState,
        player = { collapsedBottomOffsetPx ->
            ExpandablePlayer(
                state = playerSheetState,
                track = PlayerTrack(
                    id = 9662, poster = "https://cdn.displate.com/artwork/560x784/2025-02-24/7f4304e7-bab6-4fe8-9ed9-b21790c11f5f.jpg", title = "graeco", author = raw("faffdsf")
                ),
                status = PlaybackStatus.Playing,
                durationFormatted = "vix",
                isShuffleEnabled = false,
                isRepeatEnabled = false,
                isFavorite = false,
                progressProvider = { 0.33f },
                currentTimeProvider = { "03:44" },
                dispatchIntent = {},
                collapsedBottomOffsetPx = collapsedBottomOffsetPx
            )
        }
    ) {
        val isPlaying by playerViewModel.isPlaying.collectAsStateWithLifecycle(initialValue = null)
        val currentTrackId by playerViewModel.currentTrackId.collectAsStateWithLifecycle(initialValue = null)
        CompositionLocalProvider(
            LocalNavigator provides navigator,
            LocalCurrentPlayingTrackId provides currentTrackId,
            LocalCurrentPlayingTrackPaused provides isPlaying?.not(),
        ) {
            EchoFlowNavGraph()
        }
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
