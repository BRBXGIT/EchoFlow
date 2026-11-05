package com.brbx.player.composable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.components.MarqueeText
import com.brbx.design_system.components.components.WavySlider
import com.brbx.design_system.components.utils.rememberIsLargeScreen
import com.brbx.design_system.theme.gFlexFontFamily
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.utils.CommonText
import com.brbx.feature_common.utils.asString
import com.brbx.feature_common.utils.raw
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.bold.VideoAudioSound
import dev.chiksmedina.solar.bold.videoaudiosound.Pause
import dev.chiksmedina.solar.bold.videoaudiosound.Play
import dev.chiksmedina.solar.bold.videoaudiosound.SkipNext
import dev.chiksmedina.solar.bold.videoaudiosound.SkipPrevious
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.Like
import dev.chiksmedina.solar.broken.List
import dev.chiksmedina.solar.broken.TextFormatting
import dev.chiksmedina.solar.broken.VideoAudioSound
import dev.chiksmedina.solar.broken.arrows.AltArrowDown
import dev.chiksmedina.solar.broken.like.Heart
import dev.chiksmedina.solar.broken.list.Playlist2
import dev.chiksmedina.solar.broken.textformatting.Text
import dev.chiksmedina.solar.broken.videoaudiosound.Repeat
import dev.chiksmedina.solar.broken.videoaudiosound.Shuffle
import dev.chiksmedina.solar.broken.videoaudiosound.Soundwave
import echoflow.feature.player.generated.resources.Res
import echoflow.feature.player.generated.resources.player_expanded_now_playing_label
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

internal val ExpandedContainerColor
    @Composable get() = if (rememberIsLargeScreen()) {
        mColors.surfaceContainer
    } else {
        mColors.primaryContainer
    }

private val ExpandedContentColor
    @Composable get() = if (rememberIsLargeScreen()) {
        mColors.onSurface
    } else {
        mColors.onPrimaryContainer
    }

private val WideContentMaxWidth = 1240.dp
private val WideArtworkMaxSize = 480.dp
private val WideControlDeckMaxWidth = 540.dp

@Composable
internal fun ExpandedPlayer(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    ExpandedPlayerAdaptiveContainer(modifier) {
        val isLargeScreen = rememberIsLargeScreen()

        if (isLargeScreen) {
            WideExpandedPlayer(
                track = track,
                status = status,
                durationFormatted = durationFormatted,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                isFavorite = isFavorite,
                progressProvider = progressProvider,
                currentTimeProvider = currentTimeProvider,
                dispatchIntent = dispatchIntent,
                onCollapseClick = onCollapseClick,
            )
        } else {
            CompactExpandedPlayer(
                track = track,
                status = status,
                durationFormatted = durationFormatted,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                isFavorite = isFavorite,
                progressProvider = progressProvider,
                currentTimeProvider = currentTimeProvider,
                dispatchIntent = dispatchIntent,
                onCollapseClick = onCollapseClick,
            )
        }
    }

@Composable
private fun ExpandedPlayerAdaptiveContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExpandedContainerColor)
            .systemBarsPadding(),
    ) {
        CompositionLocalProvider(LocalContentColor provides ExpandedContentColor) {
            content()
        }
    }

// =========================================================================
// COMPACT LAYOUT (PHONES & PORTRAIT WINDOWS)
// =========================================================================

@Composable
private fun CompactExpandedPlayer(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CompactExpandedPlayerContainer(modifier) {
        CompactExpandedPlayerContent(
            track = track,
            status = status,
            durationFormatted = durationFormatted,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            dispatchIntent = dispatchIntent,
            onCollapseClick = onCollapseClick,
        )
    }

@Composable
private fun CompactExpandedPlayerContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = mDimens.macro2,
                vertical = mDimens.micro8,
            ),
    )

@Composable
private fun ColumnScope.CompactExpandedPlayerContent(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
) {
    TopPlayerBar(
        onCollapseClick = onCollapseClick,
        onOutputDeviceClick = { /* TODO */ },
        onQueueClick = { /* TODO */ },
    )
    CompactArtworkStage(
        poster = track.poster,
        isPlaying = status.isPlaying(),
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(mDimens.micro4))
    TrackHeader(
        title = track.title,
        author = track.author,
        onLyricsClick = { /* TODO */ },
    )
    Spacer(modifier = Modifier.height(mDimens.macro1))
    SeekBarSection(
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        durationFormatted = durationFormatted,
        onSeek = { progress ->
            dispatchIntent(PlayerIntent.Seek.SeekToProgress(progress))
        },
    )
    Micro8Spacer()
    MainPlaybackControls(
        isPlaying = status.isPlaying(),
        onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
        onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlaying) },
        onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
    )
    Micro8Spacer()
    SecondaryControlsBar(
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        isFavorite = isFavorite,
        onShuffleClick = { dispatchIntent(PlayerIntent.Mode.ToggleShuffle) },
        onRepeatClick = { dispatchIntent(PlayerIntent.Mode.ToggleRepeat) },
        onFavoriteClick = { dispatchIntent(PlayerIntent.TrackAction.ToggleFavorite) },
    )
}

@Composable
private fun CompactArtworkStage(
    poster: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(vertical = mDimens.micro8),
    ) {
        TrackArtwork(
            poster = poster,
            isPlaying = isPlaying,
        )
    }

// =========================================================================
// WIDE LAYOUT (DESKTOP, JVM, TABLETS & LANDSCAPE)
// =========================================================================

@Composable
private fun WideExpandedPlayer(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    WideExpandedPlayerContainer(modifier) {
        WideExpandedPlayerContent(
            track = track,
            status = status,
            durationFormatted = durationFormatted,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            dispatchIntent = dispatchIntent,
            onCollapseClick = onCollapseClick,
        )
    }

@Composable
private fun WideExpandedPlayerContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = mDimens.macro4,
                vertical = mDimens.macro1,
            ),
    )

@Composable
private fun ColumnScope.WideExpandedPlayerContent(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
) {
    TopPlayerBar(
        onCollapseClick = onCollapseClick,
        onOutputDeviceClick = { /* TODO */ },
        onQueueClick = { /* TODO */ },
        modifier = Modifier.widthIn(max = WideContentMaxWidth),
    )
    Spacer(modifier = Modifier.height(mDimens.macro1))
    WidePlayerBody(
        track = track,
        status = status,
        durationFormatted = durationFormatted,
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        isFavorite = isFavorite,
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        dispatchIntent = dispatchIntent,
        modifier = Modifier
            .weight(1f)
            .widthIn(max = WideContentMaxWidth),
    )
}

@Composable
private fun WidePlayerBody(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WidePlayerBodyContainer(modifier) {
        WidePlayerBodyContent(
            track = track,
            status = status,
            durationFormatted = durationFormatted,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            dispatchIntent = dispatchIntent,
        )
    }

@Composable
private fun WidePlayerBodyContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.macro4),
        content = content,
        modifier = modifier.fillMaxSize(),
    )

@Composable
private fun RowScope.WidePlayerBodyContent(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
) {
    WideArtworkPane(
        poster = track.poster,
        isPlaying = status.isPlaying(),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    )
    WideControlDeckPane(
        track = track,
        status = status,
        durationFormatted = durationFormatted,
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        isFavorite = isFavorite,
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        dispatchIntent = dispatchIntent,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    )
}

@Composable
private fun WideArtworkPane(
    poster: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(all = mDimens.micro8),
    ) {
        TrackArtwork(
            poster = poster,
            isPlaying = isPlaying,
            modifier = Modifier.sizeIn(
                maxWidth = WideArtworkMaxSize,
                maxHeight = WideArtworkMaxSize,
            ),
        )
    }

@Composable
private fun WideControlDeckPane(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WideControlDeckPaneContainer(modifier) {
        WideControlDeckCard(
            track = track,
            status = status,
            durationFormatted = durationFormatted,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            dispatchIntent = dispatchIntent,
        )
    }

@Composable
private fun WideControlDeckPaneContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        content = content,
        modifier = modifier,
    )

@Composable
private fun WideControlDeckCard(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WideControlDeckCardContainer(modifier) {
        WideControlDeckCardContent(
            track = track,
            status = status,
            durationFormatted = durationFormatted,
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            dispatchIntent = dispatchIntent,
        )
    }

@Composable
private fun WideControlDeckCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(mDimens.macro1),
        content = content,
        modifier = modifier
            .widthIn(max = WideControlDeckMaxWidth)
            .fillMaxWidth()
            .clip(RoundedCornerShape(mShapes.extraLargeRadius))
            .background(mColors.surfaceContainerHigh)
            .padding(
                horizontal = mDimens.macro3,
                vertical = mDimens.macro3,
            ),
    )

@Composable
private fun WideControlDeckCardContent(
    track: PlayerTrack,
    status: PlaybackStatus,
    durationFormatted: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
) {
    TrackHeader(
        title = track.title,
        author = track.author,
        onLyricsClick = { /* TODO */ },
    )
    SeekBarSection(
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        durationFormatted = durationFormatted,
        onSeek = { progress ->
            dispatchIntent(PlayerIntent.Seek.SeekToProgress(progress))
        },
    )
    MainPlaybackControls(
        isPlaying = status.isPlaying(),
        onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
        onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlaying) },
        onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
    )
    SecondaryControlsBar(
        isShuffleEnabled = isShuffleEnabled,
        isRepeatEnabled = isRepeatEnabled,
        isFavorite = isFavorite,
        onShuffleClick = { dispatchIntent(PlayerIntent.Mode.ToggleShuffle) },
        onRepeatClick = { dispatchIntent(PlayerIntent.Mode.ToggleRepeat) },
        onFavoriteClick = { dispatchIntent(PlayerIntent.TrackAction.ToggleFavorite) },
    )
}

// =========================================================================
// TOP BAR
// =========================================================================

@Composable
private fun TopPlayerBar(
    onCollapseClick: () -> Unit,
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TopPlayerBarContainer(modifier) {
        TopPlayerBarContent(
            onCollapseClick = onCollapseClick,
            onOutputDeviceClick = onOutputDeviceClick,
            onQueueClick = onQueueClick,
        )
    }

@Composable
private fun TopPlayerBarContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        content = content,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        modifier = modifier.fillMaxWidth(),
    )

@Composable
private fun RowScope.TopPlayerBarContent(
    onCollapseClick: () -> Unit,
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
) {
    SurfaceCircleIconButton(
        imageVector = BrokenSolar.Arrows.AltArrowDown,
        onClick = onCollapseClick,
    )
    TopBarTitle(
        text = stringResource(Res.string.player_expanded_now_playing_label),
        modifier = Modifier.weight(1f),
    )
    TopBarActionGroup(
        onOutputDeviceClick = onOutputDeviceClick,
        onQueueClick = onQueueClick,
    )
}

@Composable
private fun TopBarTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    val contentColor = LocalContentColor.current
    EllipsedText(
        text = text,
        color = ColorProducer { contentColor },
        style = mTypography.titleMedium.copy(
            fontFamily = gFlexFontFamily(),
        ),
        modifier = modifier,
    )
}

@Composable
private fun TopBarActionGroup(
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TopBarActionGroupContainer(modifier) {
        TopBarActionGroupContent(
            onOutputDeviceClick = onOutputDeviceClick,
            onQueueClick = onQueueClick,
        )
    }

@Composable
private fun TopBarActionGroupContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        content = content,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro1),
        modifier = modifier,
    )

@Composable
private fun TopBarActionGroupContent(
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
) {
    val smallRadius = mShapes.smallRadius
    val leftPillShape = RoundedCornerShape(
        topStart = CornerSize(50),
        bottomStart = CornerSize(50),
        topEnd = CornerSize(smallRadius),
        bottomEnd = CornerSize(smallRadius),
    )
    val rightPillShape = RoundedCornerShape(
        topStart = CornerSize(smallRadius),
        bottomStart = CornerSize(smallRadius),
        topEnd = CornerSize(50),
        bottomEnd = CornerSize(50),
    )

    SegmentedIconButton(
        imageVector = BrokenSolar.VideoAudioSound.Soundwave,
        shape = leftPillShape,
        onClick = onOutputDeviceClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
    SegmentedIconButton(
        imageVector = BrokenSolar.List.Playlist2,
        shape = rightPillShape,
        onClick = onQueueClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
}

// =========================================================================
// ARTWORK
// =========================================================================

@Composable
private fun TrackArtwork(
    poster: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) =
    TrackArtworkContainer(isPlaying, modifier) {
        TrackArtworkContent(poster = poster)
    }

@Composable
private fun TrackArtworkContainer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scale = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.94f,
        animationSpec = mMotion.mediumSpatialSpec(),
    )

    val materialShape = mShapes.medium
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                shape = materialShape
                clip = true
            }
            .background(mColors.surfaceContainerHighest),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurfaceVariant) {
            content()
        }
    }
}

@Composable
private fun TrackArtworkContent(
    poster: String?,
) =
    EchoFlowRemoteImage(
        model = poster,
        modifier = Modifier.fillMaxSize(),
    )

// =========================================================================
// TRACK HEADER
// =========================================================================

@Composable
private fun TrackHeader(
    title: String,
    author: CommonText,
    onLyricsClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TrackHeaderContainer(modifier) {
        TrackHeaderContent(
            title = title,
            author = author,
            onLyricsClick = onLyricsClick,
        )
    }

@Composable
private fun TrackHeaderContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        content = content,
        modifier = modifier.fillMaxWidth(),
    )

@Composable
private fun RowScope.TrackHeaderContent(
    title: String,
    author: CommonText,
    onLyricsClick: () -> Unit,
) {
    ExpandedTrackLabels(
        title = title,
        author = author,
        modifier = Modifier.weight(1f),
    )
    SurfaceCircleIconButton(
        imageVector = BrokenSolar.TextFormatting.Text,
        onClick = onLyricsClick,
    )
}

@Composable
private fun ExpandedTrackLabels(
    title: String,
    author: CommonText,
    modifier: Modifier = Modifier,
) =
    Column(
        verticalArrangement = Arrangement.spacedBy(mDimens.micro2),
        modifier = modifier,
    ) {
        ExpandedTrackLabelsContent(
            title = title,
            author = author,
        )
    }

@Composable
private fun ExpandedTrackLabelsContent(
    title: String,
    author: CommonText,
) {
    val contentColor = LocalContentColor.current
    MarqueeText(
        text = title,
        color = ColorProducer { contentColor },
        style = mTypography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            fontFamily = gFlexFontFamily(),
        ),
    )
    EllipsedText(
        text = author.asString(),
        color = ColorProducer { contentColor.copy(alpha = 0.7f) },
        style = mTypography.bodyLarge.copy(
            fontFamily = gFlexFontFamily(),
        ),
    )
}

// =========================================================================
// SEEK BAR & METADATA
// =========================================================================

@Composable
private fun SeekBarSection(
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    durationFormatted: String,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) =
    SeekBarSectionContainer(modifier) {
        SeekBarSectionContent(
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            durationFormatted = durationFormatted,
            onSeek = onSeek,
        )
    }

@Composable
private fun SeekBarSectionContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        content = content,
        verticalArrangement = Arrangement.spacedBy(mDimens.micro1),
        modifier = modifier.fillMaxWidth(),
    )

@Composable
private fun SeekBarSectionContent(
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    durationFormatted: String,
    onSeek: (Float) -> Unit,
) {
    PlayerSeekbar(
        progressProvider = progressProvider,
        onSeek = onSeek,
        modifier = Modifier.fillMaxWidth(),
    )
    SeekBarLabelsRow(
        currentTimeProvider = currentTimeProvider,
        durationFormatted = durationFormatted,
    )
}

private val InactiveSeekbarTrackColor
    @Composable get() = if (rememberIsLargeScreen()) {
        mColors.onSurfaceVariant.copy(alpha = 0.35f)
    } else {
        mColors.onPrimaryContainer.copy(alpha = 0.3f)
    }

@Composable
private fun PlayerSeekbar(
    progressProvider: () -> Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    val currentProgress = if (isDragging) dragProgress else progressProvider().coerceIn(0f, 1f)

    WavySlider(
        inactiveTrackColor = InactiveSeekbarTrackColor,
        value = currentProgress,
        onValueChange = { newProgress ->
            isDragging = true
            dragProgress = newProgress
        },
        onValueChangeFinished = {
            isDragging = false
            onSeek(dragProgress)
        },
        modifier = modifier,
    )
}

@Composable
private fun SeekBarLabelsRow(
    currentTimeProvider: () -> String,
    durationFormatted: String,
    modifier: Modifier = Modifier,
) =
    SeekBarLabelsRowContainer(modifier) {
        SeekBarLabelsRowContent(
            currentTimeProvider = currentTimeProvider,
            durationFormatted = durationFormatted,
        )
    }

@Composable
private fun SeekBarLabelsRowContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        content = content,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    )

@Composable
private fun SeekBarLabelsRowContent(
    currentTimeProvider: () -> String,
    durationFormatted: String,
) {
    CurrentTimeLabel(currentTimeProvider = currentTimeProvider)
    TimeText(text = durationFormatted)
}

@Composable
private fun CurrentTimeLabel(
    currentTimeProvider: () -> String,
) = TimeText(text = currentTimeProvider())

@Composable
private fun TimeText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val contentColor = LocalContentColor.current
    EllipsedText(
        text = text,
        color = ColorProducer { contentColor.copy(alpha = 0.8f) },
        style = mTypography.labelMedium.copy(
            fontWeight = FontWeight.Medium,
            fontFamily = gFlexFontFamily(),
        ),
        modifier = modifier,
    )
}

// =========================================================================
// MAIN PLAYBACK CONTROLS (M3 Toggle & Circle Buttons)
// =========================================================================

@Immutable
data class ColorPair(
    val container: Color,
    val content: Color,
)

private val PrimaryControlColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    )

private val SecondaryControlColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.secondary,
        content = mColors.onSecondary,
    )

private val TertiaryControlColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.tertiary,
        content = mColors.onTertiary,
    )

private val PrimarySegmentColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.onPrimaryContainer,
        content = mColors.onPrimary,
    )

private val SecondarySegmentColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.onSecondaryContainer,
        content = mColors.onSecondary,
    )

private val TertiarySegmentColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.onTertiaryContainer,
        content = mColors.onTertiary,
    )

private val SurfaceButtonColors: ColorPair
    @Composable get() = if (rememberIsLargeScreen()) {
        ColorPair(
            container = mColors.surfaceContainerHighest,
            content = mColors.onSurface,
        )
    } else {
        ColorPair(
            container = mColors.onPrimary,
            content = mColors.onPrimaryContainer,
        )
    }

private const val PressedBtnScale = 0.92f
private const val UnpressedBtnScale = 1f

@Composable
private fun MainPlaybackControls(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MainPlaybackControlsContainer(modifier) {
        MainPlaybackControlsContent(
            isPlaying = isPlaying,
            onPreviousClick = onPreviousClick,
            onPlayPauseClick = onPlayPauseClick,
            onNextClick = onNextClick,
        )
    }

@Composable
private fun MainPlaybackControlsContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        content = content,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        modifier = modifier,
    )

@Composable
private fun MainPlaybackControlsContent(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    LargeStepButton(
        imageVector = BoldSolar.VideoAudioSound.SkipPrevious,
        onClick = onPreviousClick,
    )
    LargePlayPauseButton(
        isPlaying = isPlaying,
        onClick = onPlayPauseClick,
    )
    LargeStepButton(
        imageVector = BoldSolar.VideoAudioSound.SkipNext,
        onClick = onNextClick,
    )
}

@Composable
private fun LargePlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    LargePlayPauseButtonContainer(
        isPlaying = isPlaying,
        onClick = onClick,
        modifier = modifier,
    ) {
        LargePlayPauseButtonContent(isPlaying = isPlaying)
    }

private val ControlButtonSize @Composable @ReadOnlyComposable get() = mDimens.macro8 + mDimens.macro6
private val ControlButtonRadius @Composable @ReadOnlyComposable get() = mShapes.extraLargeRadius

@Composable
private fun LargePlayPauseButtonContainer(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()

    val scale = animateFloatAsState(
        targetValue = if (isPressed.value) PressedBtnScale else UnpressedBtnScale,
        animationSpec = mMotion.pressGestureSpec(),
    )

    val cornerRadius = animateDpAsState(
        targetValue = if (isPlaying) ControlButtonRadius else ControlButtonSize / 2,
        animationSpec = mMotion.fastSpatialSpec(),
    )

    val secondaryPair = PrimaryControlColors
    val tertiaryPair = TertiaryControlColors
    val containerColor = animateColorAsState(
        targetValue = if (isPlaying) secondaryPair.container else tertiaryPair.container,
        animationSpec = mMotion.nonSpatialFastSpec(),
    )
    val contentColor = if (isPlaying) secondaryPair.content else tertiaryPair.content

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(ControlButtonSize)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                shape = RoundedCornerShape(cornerRadius.value)
                clip = true
            }
            .drawBehind {
                drawRect(color = containerColor.value)
            }
            .clickable(
                interactionSource = interactionSource,
                onClick = onClick,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

private val PlayPauseButtonIconSize @Composable @ReadOnlyComposable get() = mDimens.macro4

@Composable
private fun LargePlayPauseButtonContent(
    isPlaying: Boolean,
) =
    EchoFlowIcon(
        imageVector = if (isPlaying) BoldSolar.VideoAudioSound.Pause else BoldSolar.VideoAudioSound.Play,
        tint = LocalContentColor.current,
        modifier = Modifier.size(PlayPauseButtonIconSize),
    )

@Composable
private fun LargeStepButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    LargeStepButtonContainer(onClick, modifier) {
        LargeStepButtonContent(imageVector)
    }

private const val StepButtonSizeDivider = 1.2

@Composable
private fun LargeStepButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()

    val scale = animateFloatAsState(
        targetValue = if (isPressed.value) PressedBtnScale else UnpressedBtnScale,
        animationSpec = mMotion.pressGestureSpec(),
    )

    val primaryPair = PrimaryControlColors
    val radius = ControlButtonRadius
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(getStepButtonSize())
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                shape = RoundedCornerShape(radius)
                clip = true
            }
            .background(primaryPair.container)
            .clickable(
                interactionSource = interactionSource,
                onClick = onClick,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides primaryPair.content) {
            content()
        }
    }
}

@Composable
private fun LargeStepButtonContent(imageVector: ImageVector) =
    EchoFlowIcon(
        imageVector = imageVector,
        tint = LocalContentColor.current,
        modifier = Modifier.size(getStepButtonIconSize()),
    )

@Composable
private fun getStepButtonSize(): Dp = modifySize(ControlButtonSize)

@Composable
private fun getStepButtonIconSize(): Dp = modifySize(PlayPauseButtonIconSize)

private fun modifySize(size: Dp): Dp = (size.value / StepButtonSizeDivider).roundToInt().dp

// =========================================================================
// SECONDARY CONTROLS BAR (M3 Button Group)
// =========================================================================

private enum class ButtonGroupPosition {
    Start {
        @Composable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, PrimarySegmentColors)
    },
    Middle {
        @Composable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, SecondarySegmentColors)
    },
    End {
        @Composable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, TertiarySegmentColors)
    };

    @Composable
    abstract fun getColorPair(isSelected: Boolean): ColorPair

    @Composable
    protected fun getColorPairInternal(
        isSelected: Boolean,
        activePair: ColorPair,
    ): ColorPair =
        ColorPair(
            container = if (isSelected) activePair.container else mColors.surfaceContainerHigh,
            content = if (isSelected) activePair.content else mColors.onSurfaceVariant,
        )
}

private val SecondaryButtonWidth @Composable @ReadOnlyComposable get() = mDimens.macro8 + mDimens.macro3
private val SecondaryButtonHeight @Composable @ReadOnlyComposable get() = mDimens.macro8 + mDimens.micro3
private val SecondaryButtonRadius @Composable @ReadOnlyComposable get() = SecondaryButtonHeight / 2

@Composable
private fun SecondaryControlsBar(
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SecondaryControlsBarContainer(modifier) {
        SecondaryControlsBarContent(
            isShuffleEnabled = isShuffleEnabled,
            isRepeatEnabled = isRepeatEnabled,
            isFavorite = isFavorite,
            onShuffleClick = onShuffleClick,
            onRepeatClick = onRepeatClick,
            onFavoriteClick = onFavoriteClick,
        )
    }

@Composable
private fun SecondaryControlsBarContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro2),
        modifier = modifier
            .clip(CircleShape)
            .background(mColors.surfaceContainerLowest)
            .padding(all = mDimens.micro4),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurfaceVariant) {
            content()
        }
    }

@Composable
private fun SecondaryControlsBarContent(
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val itemModifier = Modifier.size(
        width = SecondaryButtonWidth,
        height = SecondaryButtonHeight,
    )

    SecondaryToggleSegment(
        imageVector = BrokenSolar.VideoAudioSound.Shuffle,
        isSelected = isShuffleEnabled,
        position = ButtonGroupPosition.Start,
        onClick = onShuffleClick,
        modifier = itemModifier,
    )
    SecondaryToggleSegment(
        imageVector = BrokenSolar.VideoAudioSound.Repeat,
        isSelected = isRepeatEnabled,
        position = ButtonGroupPosition.Middle,
        onClick = onRepeatClick,
        modifier = itemModifier,
    )
    SecondaryToggleSegment(
        imageVector = BrokenSolar.Like.Heart,
        isSelected = isFavorite,
        position = ButtonGroupPosition.End,
        onClick = onFavoriteClick,
        modifier = itemModifier,
    )
}

@Composable
private fun SecondaryToggleSegment(
    imageVector: ImageVector,
    isSelected: Boolean,
    position: ButtonGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SecondaryToggleSegmentContainer(
        isSelected = isSelected,
        position = position,
        onClick = onClick,
        modifier = modifier,
    ) {
        IconContent(imageVector)
    }

@Composable
private fun SecondaryToggleSegmentContainer(
    isSelected: Boolean,
    position: ButtonGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val fullRoundRadius = SecondaryButtonRadius
    val innerCornerRadius = mShapes.smallRadius

    val targetStartRadius = if (isSelected || position == ButtonGroupPosition.Start) {
        fullRoundRadius
    } else {
        innerCornerRadius
    }

    val targetEndRadius = if (isSelected || position == ButtonGroupPosition.End) {
        fullRoundRadius
    } else {
        innerCornerRadius
    }

    val startRadius = animateDpAsState(
        targetValue = targetStartRadius,
        animationSpec = mMotion.fastSpatialSpec(),
    )
    val endRadius = animateDpAsState(
        targetValue = targetEndRadius,
        animationSpec = mMotion.fastSpatialSpec(),
    )

    val colorPair = position.getColorPair(isSelected)
    val containerColor = animateColorAsState(
        targetValue = colorPair.container,
        animationSpec = mMotion.nonSpatialFastSpec(),
    )
    val contentColor = colorPair.content

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                shape = RoundedCornerShape(
                    topStart = startRadius.value,
                    bottomStart = startRadius.value,
                    topEnd = endRadius.value,
                    bottomEnd = endRadius.value,
                )
                clip = true
            }
            .drawBehind {
                drawRect(color = containerColor.value)
            }
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

// =========================================================================
// REUSABLE BUTTON COMPONENTS (Slot API: Container + Content)
// =========================================================================

@Composable
private fun SurfaceCircleIconButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SurfaceCircleIconButtonContainer(onClick, modifier) {
        IconContent(imageVector = imageVector)
    }

@Composable
private fun SurfaceCircleIconButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SurfaceButtonColors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(mDimens.macro7)
            .clip(CircleShape)
            .background(colors.container)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            content()
        }
    }
}

@Composable
private fun SegmentedIconButton(
    imageVector: ImageVector,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SegmentedIconButtonContainer(
        shape = shape,
        onClick = onClick,
        modifier = modifier,
    ) {
        IconContent(imageVector = imageVector)
    }

@Composable
private fun SegmentedIconButtonContainer(
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SurfaceButtonColors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(colors.container)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            content()
        }
    }
}

@Composable
private fun IconContent(imageVector: ImageVector) =
    EchoFlowIcon(
        imageVector = imageVector,
        tint = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro1),
    )

// =========================================================================
// Helpers
// =========================================================================

@Composable
private fun Micro8Spacer() = Spacer(modifier = Modifier.height(mDimens.micro8))

// =========================================================================
// PREVIEW
// =========================================================================

@EchoFlowPreview
@Composable
private fun ExpandedPlayerPreview() =
    ExpandedPlayer(
        track = PlayerTrack(
            id = 2361,
            poster = "comprehensam",
            title = "hendrerit",
            author = raw("usedcvnt"),
        ),
        onCollapseClick = {},
        status = PlaybackStatus.Stopped,
        durationFormatted = "02:44",
        isShuffleEnabled = true,
        isRepeatEnabled = true,
        isFavorite = false,
        progressProvider = { 0.33f },
        currentTimeProvider = { "00:32" },
        dispatchIntent = {},
    )