package com.brbx.common_app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import com.brbx.design_system.theme.mMotion
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.navigation.EchoFlowNavGraph
import com.brbx.navigation.LocalNavigator
import com.brbx.navigation.Navigator
import com.brbx.navigation.rememberNavigator
import com.brbx.player.composable.ExpandablePlayer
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

    val navigator = rememberNavigator(
        serializers = rememberSerializers(),
        startKey = startKey,
    )

    HandleAppEffects(appViewModel.screenEffects, navigator)
    HandleEchoFlowEffects(appViewModel.effects, navigator = navigator)

    // TODO Refactor
    val status = playerViewModel.status.collectAsStateWithLifecycle(initialValue = null)
    val playerSheetState = rememberPlayerSheetState()
    NavSuite(
        navigator = navigator,
        playerState = playerSheetState,
        player = { collapsedBottomOffsetPx ->
            val currentTrack by playerViewModel.currentTrack.collectAsStateWithLifecycle(initialValue = null)
            AnimatedVisibility(
                visible = currentTrack != null,
                enter = fadeIn(mMotion.nonSpatialFastSpec()) +
                        slideInVertically(mMotion.fastSpatialSpec()),
                exit = fadeOut(mMotion.nonSpatialFastSpec()) +
                        slideOutVertically(mMotion.fastSpatialSpec())
            ) {
                val progress = playerViewModel.progress.collectAsStateWithLifecycle(initialValue = null)
                ExpandablePlayer(
                    state = playerSheetState,
                    track = currentTrack ?: return@AnimatedVisibility,
                    status = status.value ?: return@AnimatedVisibility,
                    durationFormatted = progress.value?.durationFormatted ?: return@AnimatedVisibility,
                    isShuffleEnabled = false,
                    isRepeatEnabled = false,
                    isFavorite = false,
                    progressProvider = { progress.value?.progressFraction ?: 0f },
                    currentTimeProvider = { progress.value?.currentTimeFormatted ?: "" },
                    dispatchIntent = playerViewModel::dispatchIntent,
                    collapsedBottomOffsetPx = collapsedBottomOffsetPx,
                )
            }
        }
    ) {
        val currentTrackId by playerViewModel.currentTrackId.collectAsStateWithLifecycle(initialValue = null)
        CompositionLocalProvider(
            LocalNavigator provides navigator,
            LocalCurrentPlayingTrackId provides currentTrackId,
            LocalCurrentPlayingTrackPaused provides status.value?.isPlaying(),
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
