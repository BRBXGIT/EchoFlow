package com.brbx.playlist.model

import androidx.compose.runtime.Immutable
import com.brbx.playlist.Playlist

@Immutable
internal sealed interface PlaylistIntent {
    @JvmInline value class BindPlaylist(val playlist: Playlist) : PlaylistIntent

    sealed interface Load : PlaylistIntent {
        data object LoadNext : Load

        data object Refresh : Load
    }

    @JvmInline value class PlayPlaylist(val trackIndex: Int) : PlaylistIntent
}
