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
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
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
import com.brbx.design_system.components.containers.WaterfallContent
import com.brbx.design_system.components.utils.asColorProducer
import com.brbx.design_system.components.utils.rememberColorProducer
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.components.utils.rememberIsLargeScreen
import com.brbx.design_system.components.utils.rememberWithAlpha
import com.brbx.design_system.theme.gFlexFontFamily
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.domain.model.RepeatMode
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.domain.model.enums.isPlaying
import com.brbx.feature_common.model.UiUser
import com.brbx.feature_common.utils.CommonText
import com.brbx.feature_common.utils.asString
import com.brbx.feature_common.utils.raw
import com.brbx.player.model.ControlsState
import com.brbx.player.model.LikeState
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import com.brbx.player.model.SeekWith
import com.brbx.player.model.UiComment
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.bold.Like
import dev.chiksmedina.solar.bold.VideoAudioSound
import dev.chiksmedina.solar.bold.like.Heart
import dev.chiksmedina.solar.bold.videoaudiosound.Pause
import dev.chiksmedina.solar.bold.videoaudiosound.Play
import dev.chiksmedina.solar.bold.videoaudiosound.SkipNext
import dev.chiksmedina.solar.bold.videoaudiosound.SkipPrevious
import dev.chiksmedina.solar.broken.Arrows
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.Like
import dev.chiksmedina.solar.broken.List
import dev.chiksmedina.solar.broken.MessagesConversation
import dev.chiksmedina.solar.broken.TextFormatting
import dev.chiksmedina.solar.broken.VideoAudioSound
import dev.chiksmedina.solar.broken.arrows.AltArrowDown
import dev.chiksmedina.solar.broken.essentionalui.DangerCircle
import dev.chiksmedina.solar.broken.like.Heart
import dev.chiksmedina.solar.broken.list.Playlist2
import dev.chiksmedina.solar.broken.messagesconversation.ChatRoundLine
import dev.chiksmedina.solar.broken.textformatting.Text
import dev.chiksmedina.solar.broken.videoaudiosound.Repeat
import dev.chiksmedina.solar.broken.videoaudiosound.RepeatOne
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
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
                activeCommentProvider = activeCommentProvider,
                trackProvider = trackProvider,
                controlsProvider = controlsProvider,
                durationFormattedProvider = durationFormattedProvider,
                progressProvider = progressProvider,
                currentTimeProvider = currentTimeProvider,
                dispatchIntent = dispatchIntent,
                onCollapseClick = onCollapseClick,
            )
        } else {
            CompactExpandedPlayer(
                activeCommentProvider = activeCommentProvider,
                trackProvider = trackProvider,
                controlsProvider = controlsProvider,
                durationFormattedProvider = durationFormattedProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    CompactExpandedPlayerContainer(modifier) {
        CompactExpandedPlayerContent(
            activeCommentProvider = activeCommentProvider,
            trackProvider = trackProvider,
            durationFormattedProvider = durationFormattedProvider,
            controlsProvider = controlsProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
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
        activeCommentProvider = activeCommentProvider,
        trackProvider = trackProvider,
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(mDimens.micro4))
    TrackHeader(
        trackProvider = trackProvider,
        onCommentsClick = { dispatchIntent(PlayerIntent.Comments.ToggleSheetVisibility) },
        onLyricsClick = { /* TODO */ },
    )
    Spacer(modifier = Modifier.height(mDimens.macro1))
    SeekBarSection(
        trackProvider = trackProvider,
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        durationFormattedProvider = durationFormattedProvider,
        onSeeking = { progress ->
            dispatchIntent(PlayerIntent.Seek.UpdateSeekingProgress(SeekWith.Progress(progress)))
        },
        onSeekFinished = {
            dispatchIntent(PlayerIntent.Seek.FinishSeeking)
        },
    )
    Micro8Spacer()
    MainPlaybackControls(
        trackProvider = trackProvider,
        onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
        onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlayback) },
        onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
    )
    Micro8Spacer()
    SecondaryControlsBar(
        controlsProvider = controlsProvider,
        onShuffleClick = { dispatchIntent(PlayerIntent.Controls.ToggleShuffle) },
        onRepeatClick = { dispatchIntent(PlayerIntent.Controls.ToggleRepeat) },
        onFavoriteClick = { dispatchIntent(PlayerIntent.Controls.ToggleLike) },
    )
}

@Composable
private fun CompactArtworkStage(
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(vertical = mDimens.micro8),
    ) {
        TrackArtwork(
            activeCommentProvider = activeCommentProvider,
            trackProvider = trackProvider,
        )
    }

// =========================================================================
// WIDE LAYOUT (DESKTOP, JVM, TABLETS & LANDSCAPE)
// =========================================================================

@Composable
private fun WideExpandedPlayer(
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    durationFormattedProvider: () -> String,
    controlsProvider: () -> ControlsState,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    WideExpandedPlayerContainer(modifier) {
        WideExpandedPlayerContent(
            activeCommentProvider = activeCommentProvider,
            controlsProvider = controlsProvider,
            trackProvider = trackProvider,
            durationFormattedProvider = durationFormattedProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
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
        activeCommentProvider = activeCommentProvider,
        durationFormattedProvider = durationFormattedProvider,
        trackProvider = trackProvider,
        controlsProvider = controlsProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WidePlayerBodyContainer(modifier) {
        WidePlayerBodyContent(
            activeCommentProvider = activeCommentProvider,
            trackProvider = trackProvider,
            durationFormattedProvider = durationFormattedProvider,
            controlsProvider = controlsProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
) {
    WideArtworkPane(
        activeCommentProvider = activeCommentProvider,
        trackProvider = trackProvider,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    )
    WideControlDeckPane(
        trackProvider = trackProvider,
        durationFormattedProvider = durationFormattedProvider,
        controlsProvider = controlsProvider,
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
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(all = mDimens.micro8),
    ) {
        TrackArtwork(
            activeCommentProvider = activeCommentProvider,
            trackProvider = trackProvider,
            modifier = Modifier.sizeIn(
                maxWidth = WideArtworkMaxSize,
                maxHeight = WideArtworkMaxSize,
            ),
        )
    }

@Composable
private fun WideControlDeckPane(
    trackProvider: () -> PlayerTrack,
    durationFormattedProvider: () -> String,
    controlsProvider: () -> ControlsState,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WideControlDeckPaneContainer(modifier) {
        WideControlDeckCard(
            controlsProvider = controlsProvider,
            trackProvider = trackProvider,
            durationFormattedProvider = durationFormattedProvider,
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
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    WideControlDeckCardContainer(modifier) {
        WideControlDeckCardContent(
            controlsProvider = controlsProvider,
            trackProvider = trackProvider,
            durationFormattedProvider = durationFormattedProvider,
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
    trackProvider: () -> PlayerTrack,
    durationFormattedProvider: () -> String,
    controlsProvider: () -> ControlsState,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
) {
    TrackHeader(
        trackProvider = trackProvider,
        onLyricsClick = { /* TODO */ },
        onCommentsClick = { dispatchIntent(PlayerIntent.Comments.ToggleSheetVisibility) },
    )
    SeekBarSection(
        trackProvider = trackProvider,
        progressProvider = progressProvider,
        currentTimeProvider = currentTimeProvider,
        durationFormattedProvider = durationFormattedProvider,
        onSeeking = { progress ->
            dispatchIntent(PlayerIntent.Seek.UpdateSeekingProgress(SeekWith.Progress(progress)))
        },
        onSeekFinished = {
            dispatchIntent(PlayerIntent.Seek.FinishSeeking)
        }
    )
    MainPlaybackControls(
        trackProvider = trackProvider,
        onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
        onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlayback) },
        onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
    )
    SecondaryControlsBar(
        controlsProvider = controlsProvider,
        onShuffleClick = { dispatchIntent(PlayerIntent.Controls.ToggleShuffle) },
        onRepeatClick = { dispatchIntent(PlayerIntent.Controls.ToggleRepeat) },
        onFavoriteClick = { dispatchIntent(PlayerIntent.Controls.ToggleLike) },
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
        color = contentColor.asColorProducer(),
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
// ARTWORK & LIVE COMMENTS OVERLAY
// =========================================================================

private const val CommentOverlayMaxWidthFraction = 0.55f
private const val CommentCardContainerAlpha = 0.94f
private const val CommentMaxLines = 1

private val CommentCardColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surfaceContainerLowest.copy(alpha = CommentCardContainerAlpha),
        content = mColors.onSurface,
    )

private val CommentCardShape: Shape
    @Composable @ReadOnlyComposable get() = RoundedCornerShape(
        topStart = mShapes.extraLargeRadius,
        topEnd = mShapes.extraLargeRadius,
        bottomEnd = mShapes.extraLargeRadius,
        bottomStart = mShapes.smallRadius,
    )

@Composable
private fun TrackArtwork(
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) {
    val poster by rememberDerivedStateOf(trackProvider) { trackProvider().poster }
    TrackArtworkContainer(trackProvider, modifier) {
        TrackArtworkContent(poster)
        ArtworkCommentOverlay(
            activeCommentProvider = activeCommentProvider,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = mDimens.micro8)
                .fillMaxWidth(CommentOverlayMaxWidthFraction),
        )
    }
}

@Composable
private fun TrackArtworkContainer(
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isPlaying by rememberDerivedStateOf(trackProvider) { trackProvider().status.isPlaying() }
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

@Composable
private fun ArtworkCommentOverlay(
    activeCommentProvider: () -> UiComment?,
    modifier: Modifier = Modifier,
) {
    val comment = activeCommentProvider()
    WaterfallContent(
        targetState = comment,
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier,
    ) { targetComment ->
        if (targetComment != null) {
            val notNullProvider = { targetComment }
            ArtworkCommentCard(notNullProvider)
        }
    }
}

@Composable
private fun ArtworkCommentCard(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) =
    ArtworkCommentCardContainer(modifier) {
        ArtworkCommentCardContent(activeCommentProvider)
    }

@Composable
private fun ArtworkCommentCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = CommentCardColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro4),
        modifier = modifier
            .clip(CommentCardShape)
            .background(colors.container)
            .padding(
                horizontal = mDimens.micro8,
                vertical = mDimens.micro4,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            content()
        }
    }
}

@Composable
private fun ArtworkCommentCardContent(
    activeCommentProvider: () -> UiComment,
) {
    CommentAvatar(activeCommentProvider)
    CommentTextSection(activeCommentProvider)
}

@Composable
private fun CommentAvatar(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) =
    EchoFlowRemoteImage(
        model = activeCommentProvider().user.avatarUrl,
        modifier = modifier
            .size(mDimens.macro2)
            .clip(CircleShape)
            .background(mColors.primaryContainer),
    )

@Composable
private fun CommentTextSection(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) =
    Column(
        verticalArrangement = Arrangement.spacedBy(mDimens.micro1),
        modifier = modifier,
    ) {
        CommentHeaderRow(activeCommentProvider)
        CommentBodyText(activeCommentProvider)
    }

@Composable
private fun CommentHeaderRow(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        CommentAuthorText(
            activeCommentProvider = activeCommentProvider,
            modifier = Modifier.weight(1f, fill = false),
        )
        CommentTimestampText(activeCommentProvider)
    }

@Composable
private fun CommentAuthorText(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) {
    val color = mColors.primary
    val colorProducer = rememberColorProducer(color)
    val baseStyle = mTypography.labelSmall
    val fontFamily = gFlexFontFamily()
    val style = remember(baseStyle, fontFamily) {
        baseStyle.copy(
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
        )
    }

    EllipsedText(
        text = activeCommentProvider().user.name,
        color = colorProducer,
        style = style,
        modifier = modifier,
    )
}

@Composable
private fun CommentTimestampText(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) {
    val color = mColors.onSurfaceVariant
    val colorProducer = rememberColorProducer(color)
    val baseStyle = mTypography.labelSmall
    val fontFamily = gFlexFontFamily()
    val style = remember(baseStyle, fontFamily) {
        baseStyle.copy(
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily,
        )
    }

    EllipsedText(
        text = activeCommentProvider().timestamp,
        color = colorProducer,
        style = style,
        modifier = modifier,
    )
}

@Composable
private fun CommentBodyText(
    activeCommentProvider: () -> UiComment,
    modifier: Modifier = Modifier,
) {
    val contentColor = LocalContentColor.current
    val colorProducer = rememberColorProducer(contentColor)
    val baseStyle = mTypography.bodySmall
    val fontFamily = gFlexFontFamily()
    val style = remember(baseStyle, fontFamily) {
        baseStyle.copy(
            fontFamily = fontFamily,
        )
    }

    EllipsedText(
        text = activeCommentProvider().body,
        color = colorProducer,
        style = style,
        maxLines = CommentMaxLines,
        modifier = modifier,
    )
}

// =========================================================================
// TRACK HEADER
// =========================================================================

@Composable
private fun TrackHeader(
    trackProvider: () -> PlayerTrack,
    onLyricsClick: () -> Unit,
    onCommentsClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TrackHeaderContainer(modifier) {
        TrackHeaderContent(
            onCommentsClick = onCommentsClick,
            trackProvider = trackProvider,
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
    trackProvider: () -> PlayerTrack,
    onLyricsClick: () -> Unit,
    onCommentsClick: () -> Unit,
) {
    ExpandedTrackLabels(
        trackProvider = trackProvider,
        modifier = Modifier.weight(1f),
    )
    ExpandedTrackLabelsActions(onLyricsClick, onCommentsClick)
}

@Composable
private fun ExpandedTrackLabelsActions(
    onLyricsClick: () -> Unit,
    onCommentsClick: () -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro1),
    ) {
        ExpandedTrackLabelsActionsContent(onLyricsClick, onCommentsClick)
    }

@Composable
private fun ExpandedTrackLabelsActionsContent(
    onLyricsClick: () -> Unit,
    onCommentsClick: () -> Unit,
) {
    SurfaceCircleIconButton(
        imageVector = BrokenSolar.MessagesConversation.ChatRoundLine,
        onClick = onCommentsClick,
    )
    SurfaceCircleIconButton(
        imageVector = BrokenSolar.TextFormatting.Text,
        onClick = onLyricsClick,
    )
}

@Composable
private fun ExpandedTrackLabels(
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) =
    Column(
        verticalArrangement = Arrangement.spacedBy(mDimens.micro2),
        modifier = modifier,
    ) {
        ExpandedTrackLabelsContent(trackProvider)
    }

@Immutable
private data class TrackLabelsData(
    val title: String,
    val author: CommonText,
)

@Composable
private fun ExpandedTrackLabelsContent(
    trackProvider: () -> PlayerTrack,
) {
    val labels by rememberDerivedStateOf(trackProvider) {
        val track = trackProvider()
        TrackLabelsData(
            title = track.title,
            author = track.author,
        )
    }

    val contentColor = LocalContentColor.current
    val titleColorProducer = rememberColorProducer(contentColor)
    val authorColorProducer = titleColorProducer.rememberWithAlpha(0.7f)

    val fontFamily = gFlexFontFamily()
    val baseTitleStyle = mTypography.headlineSmall
    val titleStyle = remember(baseTitleStyle, fontFamily) {
        baseTitleStyle.copy(
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
        )
    }
    val baseAuthorStyle = mTypography.bodyLarge
    val authorStyle = remember(baseAuthorStyle, fontFamily) {
        baseAuthorStyle.copy(fontFamily = fontFamily)
    }

    MarqueeText(
        text = labels.title,
        color = titleColorProducer,
        style = titleStyle,
    )
    EllipsedText(
        text = labels.author.asString(),
        color = authorColorProducer,
        style = authorStyle,
    )
}

// =========================================================================
// SEEK BAR & METADATA
// =========================================================================

@Composable
private fun SeekBarSection(
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    durationFormattedProvider: () -> String,
    onSeeking: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) =
    SeekBarSectionContainer(modifier) {
        SeekBarSectionContent(
            trackProvider = trackProvider,
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            durationFormattedProvider = durationFormattedProvider,
            onSeeking = onSeeking,
            onSeekFinished = onSeekFinished,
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
    durationFormattedProvider: () -> String,
    onSeeking: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    trackProvider: () -> PlayerTrack,
) {
    PlayerSeekbar(
        trackProvider = trackProvider,
        progressProvider = progressProvider,
        modifier = Modifier.fillMaxWidth(),
        onSeeking = onSeeking,
        onSeekFinished = onSeekFinished,
    )
    SeekBarLabelsRow(
        currentTimeProvider = currentTimeProvider,
        durationFormattedProvider = durationFormattedProvider,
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
    onSeeking: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    trackProvider: () -> PlayerTrack,
    modifier: Modifier = Modifier,
) {
    val isPlaying by rememberDerivedStateOf(trackProvider) { trackProvider().status.isPlaying() }

    WavySlider(
        isWaveAnimated = isPlaying,
        inactiveTrackColor = InactiveSeekbarTrackColor,
        valueProvider = progressProvider,
        onValueChangeFinished = onSeekFinished,
        modifier = modifier,
        onValueChange = { newProgress ->
            onSeeking(newProgress)
        },
    )
}

@Composable
private fun SeekBarLabelsRow(
    currentTimeProvider: () -> String,
    durationFormattedProvider: () -> String,
    modifier: Modifier = Modifier,
) =
    SeekBarLabelsRowContainer(modifier) {
        SeekBarLabelsRowContent(
            currentTimeProvider = currentTimeProvider,
            durationFormattedProvider = durationFormattedProvider,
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
    durationFormattedProvider: () -> String,
) {
    TimeLabel(currentTimeProvider)
    TimeLabel(durationFormattedProvider)
}

@Composable
private fun TimeLabel(provider: () -> String) {
    val derived by rememberDerivedStateOf(provider) { provider() }
    TimeText(derived)
}

@Composable
private fun TimeText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val contentColor = LocalContentColor.current
    val colorProducer = rememberColorProducer(contentColor) { contentColor.copy(alpha = 0.8f) }
    val baseStyle = mTypography.labelMedium
    val fontFamily = gFlexFontFamily()
    val style = remember(baseStyle, fontFamily) {
        baseStyle.copy(
            fontWeight = FontWeight.Medium,
            fontFamily = fontFamily,
        )
    }

    EllipsedText(
        text = text,
        color = colorProducer,
        style = style,
        modifier = modifier,
    )
}

// =========================================================================
// MAIN PLAYBACK CONTROLS (M3 Toggle & Circle Buttons)
// =========================================================================

private val PrimaryControlColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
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

private val ErrorSegmentColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.errorContainer,
        content = mColors.error,
    )

private val InactiveSegmentColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surfaceContainerHigh,
        content = mColors.onSurfaceVariant,
    )

private val DisabledSegmentsColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.surfaceContainerLow,
        content = mColors.onSurfaceVariant,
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
    trackProvider: () -> PlayerTrack,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MainPlaybackControlsContainer(modifier) {
        MainPlaybackControlsContent(
            trackProvider = trackProvider,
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
    trackProvider: () -> PlayerTrack,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    LargeStepButton(
        imageVector = BoldSolar.VideoAudioSound.SkipPrevious,
        onClick = onPreviousClick,
    )
    LargePlayPauseButton(
        trackProvider = trackProvider,
        onClick = onPlayPauseClick,
    )
    LargeStepButton(
        imageVector = BoldSolar.VideoAudioSound.SkipNext,
        onClick = onNextClick,
    )
}

@Composable
private fun LargePlayPauseButton(
    trackProvider: () -> PlayerTrack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPlaying by rememberDerivedStateOf(trackProvider) { trackProvider().status.isPlaying() }
    LargePlayPauseButtonContainer(
        isPlaying = isPlaying,
        onClick = onClick,
        modifier = modifier,
    ) {
        LargePlayPauseButtonContent(isPlaying = isPlaying)
    }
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
        @ReadOnlyComposable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, PrimarySegmentColors)
    },
    Middle {
        @Composable
        @ReadOnlyComposable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, SecondarySegmentColors)
    },
    End {
        @Composable
        @ReadOnlyComposable
        override fun getColorPair(isSelected: Boolean): ColorPair =
            getColorPairInternal(isSelected, TertiarySegmentColors)
    };

    @Composable
    @ReadOnlyComposable
    abstract fun getColorPair(isSelected: Boolean): ColorPair

    @Composable
    @ReadOnlyComposable
    protected fun getColorPairInternal(
        isSelected: Boolean,
        activePair: ColorPair,
    ): ColorPair = if (isSelected) activePair else InactiveSegmentColors
}

private val SecondaryButtonWidth @Composable @ReadOnlyComposable get() = mDimens.macro8 + mDimens.macro3
private val SecondaryButtonHeight @Composable @ReadOnlyComposable get() = mDimens.macro8 + mDimens.micro3
private val SecondaryButtonRadius @Composable @ReadOnlyComposable get() = SecondaryButtonHeight / 2

@Composable
private fun SecondaryControlsBar(
    controlsProvider: () -> ControlsState,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SecondaryControlsBarContainer(modifier) {
        SecondaryControlsBarContent(
            controlsProvider = controlsProvider,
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
    controlsProvider: () -> ControlsState,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val itemModifier = Modifier.size(
        width = SecondaryButtonWidth,
        height = SecondaryButtonHeight,
    )

    ShuffleToggleSegment(
        controlsProvider = controlsProvider,
        onClick = onShuffleClick,
        modifier = itemModifier,
    )
    RepeatToggleSegment(
        controlsProvider = controlsProvider,
        onClick = onRepeatClick,
        modifier = itemModifier,
    )
    LikeToggleSegment(
        controlsProvider = controlsProvider,
        onClick = onFavoriteClick,
        modifier = itemModifier,
    )
}

@Composable
private fun ShuffleToggleSegment(
    controlsProvider: () -> ControlsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isShuffleEnabled by rememberDerivedStateOf(controlsProvider) {
        controlsProvider().isShuffleEnabled
    }
    SecondaryToggleSegment(
        icon = { BrokenSolar.VideoAudioSound.Shuffle },
        isSelected = isShuffleEnabled,
        position = ButtonGroupPosition.Start,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun RepeatToggleSegment(
    controlsProvider: () -> ControlsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val repeatMode by rememberDerivedStateOf(controlsProvider) {
        controlsProvider().repeatMode
    }
    val repeatIcon = if (repeatMode == RepeatMode.One) {
        BrokenSolar.VideoAudioSound.RepeatOne
    } else {
        BrokenSolar.VideoAudioSound.Repeat
    }
    SecondaryToggleSegment(
        icon = { repeatIcon },
        isSelected = repeatMode.isEnabled(),
        position = ButtonGroupPosition.Middle,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun LikeToggleSegment(
    controlsProvider: () -> ControlsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val likeState by rememberDerivedStateOf(controlsProvider) {
        controlsProvider().likeState
    }
    LikeToggleSegmentContainer(
        likeState = likeState,
        onClick = onClick,
        modifier = modifier,
    ) {
        LikeToggleSegmentContent(likeState = likeState)
    }
}

@Composable
private fun LikeToggleSegmentContainer(
    likeState: LikeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    SecondaryToggleSegmentContainer(
        isSelected = likeState.isExpandedShape,
        position = ButtonGroupPosition.End,
        colorPair = likeState.toColorPair(),
        enabled = likeState != LikeState.Loading,
        onClick = onClick,
        modifier = modifier,
        content = content,
    )

@Composable
private fun LikeToggleSegmentContent(
    likeState: LikeState,
) =
    WaterfallContent(
        targetState = likeState,
        contentAlignment = Alignment.Center,
    ) { state ->
        when (state) {
            LikeState.Loading -> LikeLoadingIndicator()
            LikeState.Liked -> IconContent { BoldSolar.Like.Heart }
            LikeState.NotLiked -> IconContent { BrokenSolar.Like.Heart }
            LikeState.Exception -> IconContent { BrokenSolar.EssentionalUi.DangerCircle }
        }
    }

@Composable
private fun LikeLoadingIndicator() =
    CircularWavyProgressIndicator(
        color = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro2),
    )

private val LikeState.isExpandedShape: Boolean
    get() = this == LikeState.Liked || this == LikeState.Exception

@Composable
@ReadOnlyComposable
private fun LikeState.toColorPair(): ColorPair =
    when (this) {
        LikeState.Liked -> TertiarySegmentColors
        LikeState.Exception -> ErrorSegmentColors
        LikeState.Loading -> DisabledSegmentsColors
        LikeState.NotLiked -> InactiveSegmentColors
    }

@Composable
private fun SecondaryToggleSegment(
    icon: () -> ImageVector,
    isSelected: Boolean,
    position: ButtonGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SecondaryToggleSegmentContainer(
        isSelected = isSelected,
        position = position,
        colorPair = position.getColorPair(isSelected),
        onClick = onClick,
        modifier = modifier,
    ) {
        IconContent(icon)
    }

@Composable
private fun SecondaryToggleSegmentContainer(
    isSelected: Boolean,
    position: ButtonGroupPosition,
    colorPair: ColorPair,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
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

    val containerColor = animateColorAsState(
        targetValue = colorPair.container,
        animationSpec = mMotion.nonSpatialFastSpec(),
    )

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
            .clickable(
                enabled = enabled,
                onClick = onClick,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides colorPair.content) {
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
        IconContent { imageVector }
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
        IconContent { imageVector }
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
private fun IconContent(icon: () -> ImageVector) =
    EchoFlowIcon(
        imageVector = icon(),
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
        activeCommentProvider = {
            UiComment(
                body = "dicunt",
                timestamp = "mazim",
                user = UiUser(
                    permalink = "",
                    urn = "graecis",
                    name = "Jacklyn Slater",
                    avatarUrl = "https://duckduckgo.com/?q=molestie",
                ),
                id = "",
            )
        },
        trackProvider = {
            PlayerTrack(
                status = PlaybackStatus.Playing,
                urn = "soundcloud:tracks:2361",
                poster = "comprehensam",
                title = "hendrerit",
                author = raw("usedcvnt"),
            )
        },
        onCollapseClick = {},
        durationFormattedProvider = { "02:44" },
        controlsProvider = { ControlsState() },
        progressProvider = { 0.33f },
        currentTimeProvider = { "00:32" },
        dispatchIntent = {},
    )