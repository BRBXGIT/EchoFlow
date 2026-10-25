package com.brbx.playlist.view_model

import com.brbx.mvi_core.helpers.launchActionIf
import com.brbx.playlist.model.PlaylistIntent
import kotlinx.coroutines.CoroutineDispatcher

internal interface PlaylistLoader : PlaylistViewModelDelegate<PlaylistIntent.Load>

internal class PlaylistLoaderImpl(
    override val mviScope: PlaylistMviScope,
    private val playlistStore: PlaylistStore,
    private val defaultDispatcher: CoroutineDispatcher,
) : PlaylistLoader {
    override fun invoke(intent: PlaylistIntent.Load) {
        when (intent) {
            PlaylistIntent.Load.LoadNext -> loadNext(playlistStore.playlist)
            PlaylistIntent.Load.Refresh -> refresh(playlistStore.playlist)
        }
    }

    private fun loadNext(playlist: PlaylistType?) =
        launchActionIf(
            condition = playlist is PlaylistType.Paged &&
                !mviScope.state.value.tracks.endReached &&
                !mviScope.state.value.tracks.isLoadingOrRefreshing,
            context = defaultDispatcher,
        ) { (playlist as PlaylistType.Paged).paginator.loadNext() }

    private fun refresh(playlist: PlaylistType?) =
        launchActionIf(
            condition = playlist is PlaylistType.Paged &&
                !mviScope.state.value.tracks.isRefreshing,
            context = defaultDispatcher,
        ) { (playlist as PlaylistType.Paged).paginator.refresh() }
}
