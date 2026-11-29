package com.brbx.playlist.composable

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brbx.design_system.components.components.EchoFlowScaffold
import com.brbx.design_system.theme.mColors
import com.brbx.feature_common.composable.HandleEchoFlowEffects
import com.brbx.feature_common.utils.asString
import com.brbx.playlist.Playlist
import com.brbx.playlist.model.PlaylistIntent
import com.brbx.playlist.view_model.PlaylistViewModel
import org.koin.compose.viewmodel.koinViewModel

internal val scaffoldContainerColor @Composable @ReadOnlyComposable get() = mColors.surface

@Composable
internal fun PlaylistScaffold(playlist: Playlist) {
    val viewModel = koinViewModel<PlaylistViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dispatchIntent = viewModel::dispatchIntent

    HandlePlaylist(playlist, dispatchIntent)
    HandleEchoFlowEffects(viewModel.effects)

    EchoFlowScaffold(
        containerColor = scaffoldContainerColor,
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        GoBackButton(
            postEffect = viewModel::postEffect,
            modifier = Modifier
                .padding(paddingValues = innerPadding)
                .zIndex(4f),
        )

        PlaylistContent(
            scaffoldPadding = innerPadding,
            playlistName = state.title.asString(),
            tracks = state.tracks.items,
            isInitialLoading = state.tracks.isInitialLoading,
            isLoading = state.tracks.isLoadingOrRefreshing,
            canLoadNext = !state.tracks.endReached,
            dispatchIntent = dispatchIntent,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun HandlePlaylist(
    playlist: Playlist,
    dispatchIntent: (PlaylistIntent) -> Unit,
) =
    LaunchedEffect(key1 = playlist) {
        dispatchIntent(PlaylistIntent.BindPlaylist(playlist))
    }
