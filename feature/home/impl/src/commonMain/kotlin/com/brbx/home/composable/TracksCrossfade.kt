package com.brbx.home.composable

import androidx.compose.animation.Crossfade
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.TrackItem
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun TracksCrossfade(
    loading: Boolean,
    tracks: ImmutableList<TrackItem>,
    modifier: Modifier = Modifier,
    loadingContent: @Composable () -> Unit,
    emptyContent: @Composable () -> Unit,
    listContent: @Composable (ImmutableList<TrackItem>) -> Unit,
) {
    val mode = when {
        loading && tracks.isEmpty() -> ContentMode.Loading
        tracks.isEmpty() -> ContentMode.Empty
        else -> ContentMode.List
    }
    Crossfade(
        modifier = modifier,
        targetState = mode,
        animationSpec = mMotion.nonSpatialExtraFastSpec(),
    ) { target ->
        when (target) {
            ContentMode.Loading -> loadingContent()
            ContentMode.Empty -> emptyContent()
            ContentMode.List -> listContent(tracks)
        }
    }
}

private enum class ContentMode {
    Loading,
    Empty,
    List,
}

@Composable
@EchoFlowPreview
private fun TracksCrossfadePreview() =
    TracksCrossfade(
        loading = false,
        tracks = persistentListOf(),
        loadingContent = { Text("Loading...", color = mColors.onBackground) },
        emptyContent = { Text("Empty", color = mColors.onBackground) },
        listContent = { Text("List", color = mColors.onBackground) },
    )
