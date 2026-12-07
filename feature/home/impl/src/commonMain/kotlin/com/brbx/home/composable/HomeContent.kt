package com.brbx.home.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.components.TrackAccess
import com.brbx.design_system.components.components.TrackItem
import com.brbx.design_system.theme.mDimens
import com.brbx.home.model.HomeIntent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun HomeContent(
    recentLoading: Boolean,
    dailyMixLoading: Boolean,
    dailyMixTracks: ImmutableList<TrackItem>,
    recentTracks: ImmutableList<TrackItem>,
    recentlyPosters: ImmutableList<String?>,
    dispatchIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
    scaffoldPadding: PaddingValues,
) =
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(mDimens.micro8),
        contentPadding = PaddingValues(
            top = mDimens.micro8 + scaffoldPadding.calculateTopPadding(),
            bottom = mDimens.micro8 + scaffoldPadding.calculateBottomPadding(),
        ),
        modifier = modifier,
    ) {
        dailyMixTracks(dailyMixLoading, dailyMixTracks, recentlyPosters, dispatchIntent)

        recentTracks(recentLoading, recentTracks, dispatchIntent)
    }

private val PreviewTracks = persistentListOf(
    TrackItem(
        urn = "soundcloud:tracks:1",
        title = "Midnight City",
        poster = null,
        artist = "M83",
        access = TrackAccess.Playable,
    ),
    TrackItem(
        urn = "soundcloud:tracks:2",
        title = "Starboy",
        poster = null,
        artist = "The Weeknd",
        access = TrackAccess.Preview,
    ),
    TrackItem(
        urn = "soundcloud:tracks:3",
        title = "Get Lucky",
        poster = null,
        artist = "Daft Punk",
        access = TrackAccess.Playable,
    ),
    TrackItem(
        urn = "soundcloud:tracks:4",
        title = "Resonance",
        poster = null,
        artist = "HOME",
        access = TrackAccess.Blocked,
    ),
)

@Composable
@EchoFlowScreenPreview
private fun HomeContentWithItemsPreview() =
    HomeContent(
        scaffoldPadding = PaddingValues(),
        recentLoading = false,
        dailyMixLoading = false,
        dailyMixTracks = PreviewTracks,
        recentTracks = PreviewTracks,
        recentlyPosters = persistentListOf(null, null, null),
        dispatchIntent = {},
    )

@Composable
@EchoFlowScreenPreview
private fun HomeContentShimmerPreview() =
    HomeContent(
        scaffoldPadding = PaddingValues(),
        recentLoading = true,
        dailyMixLoading = true,
        dailyMixTracks = persistentListOf(),
        recentTracks = persistentListOf(),
        recentlyPosters = persistentListOf(),
        dispatchIntent = {},
    )

@Composable
@EchoFlowScreenPreview
private fun HomeContentEmptyPreview() =
    HomeContent(
        scaffoldPadding = PaddingValues(),
        recentLoading = false,
        dailyMixLoading = false,
        dailyMixTracks = persistentListOf(),
        recentTracks = persistentListOf(),
        recentlyPosters = persistentListOf(),
        dispatchIntent = {},
    )
