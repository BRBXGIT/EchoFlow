package com.brbx.home.composable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.EchoFlowBadge
import com.brbx.design_system.components.components.EchoFlowBadgeDefaults
import com.brbx.design_system.components.components.EchoFlowFilledTonalIconButton
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EchoFlowSectionCard
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.components.TrackAccess
import com.brbx.design_system.components.components.TrackItem
import com.brbx.design_system.components.containers.ScrollableLazyHorizontalStaggeredGrid
import com.brbx.design_system.components.di.currentPlayingTrackUrn
import com.brbx.design_system.components.utils.asColorProducer
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.components.utils.rememberWithAlpha
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.home.model.HomeIntent
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.arrows.AltArrowRight
import echoflow.core.design_system.components.generated.resources.DesignComponentsRes
import echoflow.core.design_system.components.generated.resources.track_preview_short_label
import echoflow.core.design_system.components.generated.resources.unknown_artist_label
import echoflow.feature.home.impl.generated.resources.Res
import echoflow.feature.home.impl.generated.resources.recent_tracks_empty_label
import echoflow.feature.home.impl.generated.resources.recent_tracks_section_title
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private val ItemPadding: Dp
    @Composable @ReadOnlyComposable get() = mDimens.micro5
private val ItemSpacing: Dp
    @Composable @ReadOnlyComposable get() = mDimens.micro5
private val ItemPosterSize
    @Composable @ReadOnlyComposable get() = mDimens.macro7

private val ItemShapeCornerSize
    @Composable @ReadOnlyComposable get() = mShapes.smallRadius
private val ItemPosterShape = CircleShape
private val PreviewBadgeMinSize: Dp
    @Composable @ReadOnlyComposable get() = mDimens.micro8
private val PreviewBadgePadding: PaddingValues
    @Composable @ReadOnlyComposable get() = PaddingValues(
        horizontal = mDimens.micro2,
        vertical = mDimens.zero,
    )

private const val RecentTracksKey = "RecentTracksKey"

internal fun LazyListScope.recentTracks(
    recentLoading: Boolean,
    tracks: ImmutableList<TrackItem>,
    dispatchIntent: (HomeIntent) -> Unit,
) =
    item(RecentTracksKey) {
        RecentTracks(
            recentLoading = recentLoading,
            tracks = tracks,
            dispatchIntent = dispatchIntent,
            modifier = Modifier
                .animateItem()
                .padding(horizontal = mDimens.micro8),
        )
    }

@Composable
private fun RecentTracks(
    recentLoading: Boolean,
    tracks: ImmutableList<TrackItem>,
    dispatchIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
    rowCount: Int = 3,
) =
    EchoFlowSectionCard(modifier = modifier) {
        RecentTracksContent(
            recentLoading = recentLoading,
            tracks = tracks,
            onFullClick = { dispatchIntent(HomeIntent.Playlists.OpenRecent) },
            onTrackClick = { dispatchIntent(HomeIntent.Player.PlayRecent(trackIndex = it)) },
            rowCount = rowCount,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = mMotion.mediumSpatialSpec()),
        )
    }

@Composable
private fun RecentTracksContent(
    recentLoading: Boolean,
    tracks: ImmutableList<TrackItem>,
    onFullClick: () -> Unit,
    onTrackClick: (Int) -> Unit,
    rowCount: Int,
    modifier: Modifier = Modifier,
) =
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(mDimens.micro5),
    ) {
        RecentTracksHeader(
            fullButtonEnabled = !recentLoading && tracks.isNotEmpty(),
            onFullClick = onFullClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = mDimens.micro8),
        )

        RecentTracksGrid(
            recentLoading = recentLoading,
            tracks = tracks,
            rowCount = rowCount,
            onTrackClick = onTrackClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }

@Composable
private fun RecentTracksHeader(
    fullButtonEnabled: Boolean,
    onFullClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(Res.string.recent_tracks_section_title),
            style = mTypography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = mColors.onSurface,
            ),
        )

        EchoFlowFilledTonalIconButton(
            enabled = fullButtonEnabled,
            onClick = onFullClick,
            imageVector = BrokenSolar.Arrows.AltArrowRight,
        )
    }

@Composable
private fun RecentTracksGrid(
    recentLoading: Boolean,
    tracks: ImmutableList<TrackItem>,
    rowCount: Int,
    onTrackClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentPlayingUrn = currentPlayingTrackUrn
    TracksCrossfade(
        modifier = modifier,
        loading = recentLoading,
        tracks = tracks,
        emptyContent = { Empty() },
        listContent = { currentTracks ->
            RecentTracksContainer(
                modifier = Modifier.fillMaxWidth(),
                rowCount = rowCount,
            ) {
                tracks(currentPlayingUrn, currentTracks, onTrackClick)
            }
        },
        loadingContent = {
            val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
            RecentTracksContainer(
                withScroll = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .shimmer(customShimmer = shimmerInstance),
                rowCount = rowCount,
            ) { loading() }
        },
    )
}

@Composable
private fun Empty() =
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = mDimens.micro8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.recent_tracks_empty_label),
            style = mTypography.bodyLarge,
            color = mColors.onSurfaceVariant,
        )
    }

private fun LazyStaggeredGridScope.tracks(
    currentPlayingUrn: String?,
    tracks: ImmutableList<TrackItem>,
    onTrackClick: (Int) -> Unit
) =
    itemsIndexed(
        items = tracks,
        key = { _, track -> track.urn },
    ) { index, track ->
        val itemWidth = remember(track.urn) { calculateTrackContentWidth(key = track.urn) }
        RecentTrackItem(
            track = track,
            isPlaying = track.urn == currentPlayingUrn,
            onClick = { onTrackClick(index) },
            modifier = Modifier
                .animateItem()
                .width(itemWidth),
        )
    }

private fun LazyStaggeredGridScope.loading() =
    items(count = 10, key = { it }) { index ->
        val itemWidth = remember(index) { calculateTrackContentWidth(key = index) }
        RecentTrackItemShimmer(
            modifier = Modifier
                .animateItem()
                .width(itemWidth),
        )
    }

@Composable
private fun RecentTracksContainer(
    modifier: Modifier = Modifier,
    withScroll: Boolean = true,
    rowCount: Int,
    content: LazyStaggeredGridScope.() -> Unit,
) {
    val recentTrackItemHeight = ItemPosterSize + (ItemPadding * 2)
    val verticalSpacing = mDimens.micro6
    val recentTracksGridHeight = (recentTrackItemHeight * rowCount) + (verticalSpacing * (rowCount - 1))
    ScrollableLazyHorizontalStaggeredGrid(
        userScrollEnabled = withScroll,
        rows = StaggeredGridCells.Fixed(count = rowCount),
        modifier = modifier.height(recentTracksGridHeight),
        contentPadding = PaddingValues(horizontal = mDimens.micro8),
        horizontalItemSpacing = mDimens.micro6,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        content = content,
    )
}

private fun calculateTrackContentWidth(key: Any): Dp {
    var hash = key.hashCode() xor 0x45d9f3b
    hash = (hash xor (hash ushr 16)) * 0x45d9f3b
    hash = (hash xor (hash ushr 16)) * 0x45d9f3b
    hash = hash xor (hash ushr 16)

    val minWidth = 120
    val maxWidth = 210
    val widthDp = minWidth + (abs(hash) % (maxWidth - minWidth + 1))
    return widthDp.dp
}

@Composable
private fun RecentTrackItem(
    track: TrackItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    RecentTrackItemContainer(
        isPlaying = isPlaying,
        onClick = onClick,
        modifier = modifier,
    ) {
        RecentTrackItemContent(
            isPlaying = isPlaying,
            isPreview = track.access == TrackAccess.Preview,
            poster = track.poster,
            title = track.title,
            artist = track.artist ?: stringResource(resource = DesignComponentsRes.string.unknown_artist_label),
        )
    }

@Composable
private fun RecentTrackItemShimmer(
    modifier: Modifier = Modifier,
) =
    RecentTrackItemShimmerContainer(modifier) {
        RecentTrackItemShimmerContent()
    }

@Composable
private fun RecentTrackItemContainer(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val backgroundColorState = colorState(
        targetValue = if (isPlaying) mColors.primaryContainer else mColors.surfaceContainerHigh,
    )
    val shapeCornerState = animateDpAsState(
        targetValue = if (!isPlaying) ItemShapeCornerSize else 100.dp,
        animationSpec = mMotion.softEffectSpec(),
        label = "RecentTrackContainerCorner",
    )

    Box(
        content = content,
        modifier = modifier
            .graphicsLayer {
                val radiusPx = shapeCornerState.value.toPx()
                shape = RoundedCornerShape(radiusPx)
                clip = true
            }
            .drawBehind {
                drawRect(color = backgroundColorState.value)
            }
            .clickable(onClick = onClick),
    )
}

@Composable
private fun colorState(targetValue: Color): State<Color> =
    animateColorAsState(targetValue, animationSpec = mMotion.nonSpatialFastSpec())

@Composable
private fun RecentTrackItemContent(
    isPlaying: Boolean,
    isPreview: Boolean,
    poster: String?,
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
) {
    val colorProducer = colorState(
        targetValue = if (isPlaying) mColors.onPrimaryContainer else mColors.onSurface,
    ).rememberWith { asColorProducer() }

    Row(
        modifier = modifier.padding(all = ItemPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = ItemSpacing),
    ) {
        EchoFlowRemoteImage(
            model = poster,
            modifier = Modifier
                .size(size = ItemPosterSize)
                .clip(shape = ItemPosterShape),
        )

        RecentTrackLabels(
            isPlaying = isPlaying,
            isPreview = isPreview,
            title = title,
            artist = artist,
            colorProducer = colorProducer,
        )
    }
}

@Composable
private fun RecentTrackLabels(
    isPlaying: Boolean,
    isPreview: Boolean,
    title: String,
    artist: String,
    colorProducer: ColorProducer,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
    ) {
        EllipsedText(
            text = title,
            style = mTypography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = colorProducer,
        )
        val descriptionColor = colorProducer.rememberWithAlpha(0.7f)
        if (isPreview) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(space = mDimens.micro2),
            ) {
                val colors = if (isPlaying) EchoFlowBadgeDefaults.onPrimaryContainerColors else EchoFlowBadgeDefaults.defaultColors
                EchoFlowBadge(
                    colors = colors,
                    text = stringResource(resource = DesignComponentsRes.string.track_preview_short_label),
                    contentPadding = PreviewBadgePadding,
                    modifier = Modifier.defaultMinSize(
                        minWidth = PreviewBadgeMinSize,
                        minHeight = PreviewBadgeMinSize,
                    ),
                )
                EllipsedText(
                    text = artist,
                    style = mTypography.labelMedium,
                    color = descriptionColor,
                )
            }
        } else {
            EllipsedText(
                text = artist,
                style = mTypography.labelMedium,
                color = descriptionColor,
            )
        }
    }
}

@Composable
private fun RecentTrackItemShimmerContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) =
    Box(
        modifier = modifier
            .clip(shape = RoundedCornerShape(ItemShapeCornerSize))
            .background(
                color = mColors.surfaceContainerHigh.copy(alpha = 0.75f),
            ),
    ) {
        content()
    }

@Composable
private fun RecentTrackItemShimmerContent(
    modifier: Modifier = Modifier,
) =
    Row(
        modifier = modifier.padding(all = ItemPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = ItemSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(size = ItemPosterSize)
                .background(
                    color = mColors.surfaceContainerHighest,
                    shape = ItemPosterShape,
                ),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(space = mDimens.micro2),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = mDimens.micro6)
                    .background(
                        color = mColors.surfaceContainerHighest,
                        shape = mShapes.small,
                    ),
            )
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = mDimens.micro4)
                    .background(
                        color = mColors.surfaceContainerHighest,
                        shape = mShapes.small,
                    ),
            )
        }
    }

@Composable
@EchoFlowPreview
private fun RecentTrackItemPreview() =
    Column(verticalArrangement = Arrangement.spacedBy(mDimens.micro4)) {
        Row(horizontalArrangement = Arrangement.spacedBy(mDimens.micro4)) {
            RecentTrackItem(
                isPlaying = false,
                track = TrackItem(urn = "soundcloud:tracks:1", poster = null, title = "143 ways to lose yourself", artist = null, access = TrackAccess.Playable),
                onClick = {},
            )
            RecentTrackItem(
                isPlaying = true,
                track = TrackItem(urn = "soundcloud:tracks:2", poster = null, title = "Over the Horizon", artist = "Samsung", access = TrackAccess.Playable),
                onClick = {},
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(mDimens.micro4)) {
            RecentTrackItem(
                isPlaying = false,
                track = TrackItem(urn = "soundcloud:tracks:3", poster = null, title = "Starboy", artist = "The Weeknd", access = TrackAccess.Preview),
                onClick = {},
            )
            RecentTrackItem(
                isPlaying = true,
                track = TrackItem(urn = "soundcloud:tracks:4", poster = null, title = "Get Lucky", artist = "Daft Punk", access = TrackAccess.Preview),
                onClick = {},
            )
        }
    }

@Composable
@EchoFlowPreview
private fun RecentTracksPreview() =
    RecentTracks(
        recentLoading = false,
        tracks = persistentListOf(
            TrackItem(urn = "soundcloud:tracks:1", title = "Midnight City", poster = null, artist = "M83", access = TrackAccess.Playable),
            TrackItem(urn = "soundcloud:tracks:2", title = "Starboy", poster = null, artist = "The Weeknd", access = TrackAccess.Preview),
            TrackItem(urn = "soundcloud:tracks:3", title = "Get Lucky", poster = null, artist = "Daft Punk", access = TrackAccess.Playable),
            TrackItem(urn = "soundcloud:tracks:4", title = "Resonance", poster = null, artist = "HOME", access = TrackAccess.Preview),
            TrackItem(urn = "soundcloud:tracks:5", title = "143 ways to lose yourself", poster = null, artist = "usedcvnt", access = TrackAccess.Playable),
            TrackItem(urn = "soundcloud:tracks:6", title = "Over the Horizon", poster = null, artist = "Samsung", access = TrackAccess.Playable),
        ),
        modifier = Modifier.padding(all = mDimens.micro8),
        dispatchIntent = {},
    )

@Composable
@EchoFlowPreview
private fun RecentTracksLoadingPreview() =
    RecentTracks(
        recentLoading = true,
        tracks = persistentListOf(),
        modifier = Modifier.padding(all = mDimens.micro8),
        dispatchIntent = {},
    )

@Composable
@EchoFlowPreview
private fun RecentTracksEmptyPreview() =
    RecentTracks(
        recentLoading = false,
        tracks = persistentListOf(),
        modifier = Modifier.padding(all = mDimens.micro8),
        dispatchIntent = {},
    )
