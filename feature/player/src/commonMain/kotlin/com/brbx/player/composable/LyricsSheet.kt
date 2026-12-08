package com.brbx.player.composable

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.components.EchoFlowEmptyPlaceholder
import com.brbx.design_system.components.components.EchoFlowErrorPlaceholder
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowLoadingPlaceholder
import com.brbx.design_system.components.components.EchoFlowSheet
import com.brbx.design_system.components.components.EchoFlowSheetAdaptiveContainer
import com.brbx.design_system.components.containers.SlideUpVisibility
import com.brbx.design_system.components.utils.rememberColorProducer
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.SeekWith
import com.brbx.player.model.UiLyricLine
import com.brbx.player.model.UiTrackLyrics
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.TextFormatting
import dev.chiksmedina.solar.broken.VideoAudioSound
import dev.chiksmedina.solar.broken.textformatting.TextCross
import dev.chiksmedina.solar.broken.videoaudiosound.MusicNotes
import dev.chiksmedina.solar.broken.videoaudiosound.Soundwave
import dev.chiksmedina.solar.broken.videoaudiosound.VinylRecord
import echoflow.feature.player.generated.resources.Res
import echoflow.feature.player.generated.resources.lyrics_error_description
import echoflow.feature.player.generated.resources.lyrics_error_title
import echoflow.feature.player.generated.resources.lyrics_follow_button_label
import echoflow.feature.player.generated.resources.lyrics_instrumental_description
import echoflow.feature.player.generated.resources.lyrics_instrumental_title
import echoflow.feature.player.generated.resources.lyrics_not_found_description
import echoflow.feature.player.generated.resources.lyrics_not_found_title
import echoflow.feature.player.generated.resources.lyrics_track_not_selected_description
import echoflow.feature.player.generated.resources.lyrics_track_not_selected_title
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

// =========================================================================
// CONFIGURATION
// =========================================================================

private const val ActiveLineViewportFraction = 0.28f
private const val ManualScrollResumeDelayMs = 4000L

private const val ActiveLineAlpha = 1f
private const val UpcomingLineAlpha = 0.48f
private const val PassedLineAlpha = 0.28f

private const val ActiveLineScale = 1f
private const val InactiveLineScale = 0.92f
private val LyricScaleOrigin = TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0.5f)

private val TopFadeHeight = 28.dp
private val BottomFadeHeight = 56.dp
private val LyricsBottomTailPadding = 160.dp

private const val InterludeDotCount = 3
private const val InterludePulseDurationMs = 1400
private val InterludeDotSize = 7.dp
private const val InterludeInactiveDotAlpha = 0.7f
private const val InterludeMinDotScale = 0.72f

private const val SyncedLineItemType = "LyricsList_SyncedLineItemType"
private const val SyncedInterludeItemType = "LyricsList_SyncedInterludeItemType"
private const val PlainLineItemType = "LyricsList_PlainLineItemType"
private const val PlainSpacerItemType = "LyricsList_PlainSpacerItemType"

// =========================================================================
// COLORS CONFIGURATION
// =========================================================================

private val LyricsTextColor: Color
    @Composable @ReadOnlyComposable get() = mColors.onSurface

private val LyricsFadeColor: Color
    @Composable @ReadOnlyComposable get() = mColors.surfaceContainerLow

private val FollowPillColors: ColorPair
    @Composable @ReadOnlyComposable get() = ColorPair(
        container = mColors.primaryContainer,
        content = mColors.onPrimaryContainer,
    )

// =========================================================================
// ROOT SHEET CONTAINER
// =========================================================================

@Composable
fun LyricsSheet(
    isVisibleProvider: () -> Boolean,
    lyricsProvider: () -> UiTrackLyrics,
    currentLineIndexProvider: () -> Int?,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    LyricsSheetContainer(
        isVisibleProvider = isVisibleProvider,
        dispatchIntent = dispatchIntent,
        modifier = modifier,
    ) {
        EchoFlowSheetAdaptiveContainer(Modifier.fillMaxWidth()) {
            LyricsSheetContent(
                lyricsProvider = lyricsProvider,
                currentLineIndexProvider = currentLineIndexProvider,
                dispatchIntent = dispatchIntent,
            )
        }
    }

@Composable
private fun LyricsSheetContainer(
    isVisibleProvider: () -> Boolean,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    EchoFlowSheet(
        isVisible = isVisibleProvider,
        onDismissRequest = { dispatchIntent(PlayerIntent.Lyrics.ToggleSheetVisibility) },
        modifier = modifier,
        content = content
    )

// =========================================================================
// SHEET CONTENT & STATE ROUTING
// =========================================================================

@Composable
private fun LyricsSheetContent(
    lyricsProvider: () -> UiTrackLyrics,
    currentLineIndexProvider: () -> Int?,
    dispatchIntent: (PlayerIntent) -> Unit,
) =
    Crossfade(
        targetState = lyricsProvider(),
        animationSpec = mMotion.nonSpatialFastSpec(),
        modifier = Modifier.fillMaxSize(),
    ) { key ->
        when (key) {
            UiTrackLyrics.TrackNotSelected -> LyricsInfoPlaceholder(
                icon = BrokenSolar.VideoAudioSound.VinylRecord,
                titleRes = Res.string.lyrics_track_not_selected_title,
                descriptionRes = Res.string.lyrics_track_not_selected_description,
                modifier = Modifier.fillMaxSize(),
            )
            UiTrackLyrics.Error -> LyricsErrorPlaceholder(
                onRetry = { dispatchIntent(PlayerIntent.Lyrics.RetryLoad) },
                modifier = Modifier.fillMaxSize(),
            )
            UiTrackLyrics.Loading -> EchoFlowLoadingPlaceholder(Modifier.fillMaxSize())
            UiTrackLyrics.Instrumental -> LyricsInfoPlaceholder(
                icon = BrokenSolar.VideoAudioSound.MusicNotes,
                titleRes = Res.string.lyrics_instrumental_title,
                descriptionRes = Res.string.lyrics_instrumental_description,
                modifier = Modifier.fillMaxSize(),
            )
            UiTrackLyrics.NotFound -> LyricsInfoPlaceholder(
                icon = BrokenSolar.TextFormatting.TextCross,
                titleRes = Res.string.lyrics_not_found_title,
                descriptionRes = Res.string.lyrics_not_found_description,
                modifier = Modifier.fillMaxSize(),
            )
            is UiTrackLyrics.Plain -> PlainLyricsSection(
                text = key.text,
                modifier = Modifier.fillMaxSize(),
            )
            is UiTrackLyrics.Synced -> SyncedLyricsSection(
                modifier = Modifier.fillMaxSize(),
                lines = key.lines,
                currentIndexProvider = currentLineIndexProvider,
                onLineClick = { line ->
                    dispatchIntent(PlayerIntent.Seek.UpdateSeekingProgress(SeekWith.PositionMs(line.startTimeMs)))
                },
            )
        }
    }

// =========================================================================
// STATE PLACEHOLDERS
// =========================================================================

@Composable
private fun LyricsInfoPlaceholder(
    icon: ImageVector,
    titleRes: StringResource,
    descriptionRes: StringResource,
    modifier: Modifier = Modifier,
) =
    EchoFlowEmptyPlaceholder(
        icon = icon,
        title = stringResource(titleRes),
        description = stringResource(descriptionRes),
        modifier = modifier,
    )

@Composable
private fun LyricsErrorPlaceholder(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) =
    EchoFlowErrorPlaceholder(
        onRetry = onRetry,
        title = stringResource(Res.string.lyrics_error_title),
        description = stringResource(Res.string.lyrics_error_description),
        modifier = modifier,
    )

// =========================================================================
// PLAIN LYRICS SECTION
// =========================================================================

private sealed interface PlainLineEntry {
    val id: Int

    data class Text(override val id: Int, val value: String) : PlainLineEntry
    data class Spacer(override val id: Int) : PlainLineEntry
}

private fun String.toPlainLineEntries(): ImmutableList<PlainLineEntry> {
    val rawLines = trim().lines()
    val entries = ArrayList<PlainLineEntry>(rawLines.size)
    var prevWasBlank = false
    rawLines.forEachIndexed { index, raw ->
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            if (!prevWasBlank && entries.isNotEmpty()) {
                entries.add(PlainLineEntry.Spacer(id = index))
                prevWasBlank = true
            }
        } else {
            entries.add(PlainLineEntry.Text(id = index, value = trimmed))
            prevWasBlank = false
        }
    }
    return entries.toPersistentList()
}

@Composable
private fun PlainLyricsSection(
    text: String,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val entries = remember(text) { text.toPlainLineEntries() }

    LaunchedEffect(entries) {
        listState.scrollToItem(0)
    }

    LyricsListContainer(listState = listState, modifier = modifier) {
        items(
            items = entries,
            key = { it.id },
            contentType = { entry ->
                when (entry) {
                    is PlainLineEntry.Text -> PlainLineItemType
                    is PlainLineEntry.Spacer -> PlainSpacerItemType
                }
            },
        ) { entry ->
            when (entry) {
                is PlainLineEntry.Text -> LyricLineText(text = entry.value)
                is PlainLineEntry.Spacer -> Spacer(modifier = Modifier.height(mDimens.micro4))
            }
        }
    }
}

// =========================================================================
// SYNCED LYRICS SECTION
// =========================================================================

private enum class SyncedLineStatus(
    val targetAlpha: Float,
    val targetScale: Float,
) {
    Passed(targetAlpha = PassedLineAlpha, targetScale = InactiveLineScale),
    Active(targetAlpha = ActiveLineAlpha, targetScale = ActiveLineScale),
    Upcoming(targetAlpha = UpcomingLineAlpha, targetScale = InactiveLineScale),
}

private fun Int?.toSyncedLineStatus(lineIndex: Int): SyncedLineStatus =
    when {
        this == null -> SyncedLineStatus.Upcoming
        lineIndex < this -> SyncedLineStatus.Passed
        lineIndex == this -> SyncedLineStatus.Active
        else -> SyncedLineStatus.Upcoming
    }

private data class SyncedScrollTarget(
    val targetIndex: Int,
    val isPaused: Boolean,
    val viewportHeight: Int,
)

@Composable
private fun SyncedLyricsSection(
    lines: ImmutableList<UiLyricLine>,
    currentIndexProvider: () -> Int?,
    onLineClick: (UiLyricLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val isAutoScrollPaused = remember(lines) { mutableStateOf(false) }
    val manualScrollSignal = remember(lines) { mutableIntStateOf(0) }

    val userScrollConnection = remember(lines) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && consumed.y != 0f) {
                    manualScrollSignal.intValue++
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(listState, lines) {
        snapshotFlow { manualScrollSignal.intValue }
            .collectLatest { signal ->
                if (signal > 0) {
                    isAutoScrollPaused.value = true
                    delay(ManualScrollResumeDelayMs.milliseconds)
                    if (listState.isScrollInProgress) {
                        snapshotFlow { listState.isScrollInProgress }.first { !it }
                    }
                    isAutoScrollPaused.value = false
                    manualScrollSignal.intValue = 0
                }
            }
    }

    SyncedAutoScrollEffect(
        listState = listState,
        lines = lines,
        currentIndexProvider = currentIndexProvider,
        isPausedProvider = { isAutoScrollPaused.value },
    )

    SyncedLyricsSectionContainer(
        modifier = modifier.nestedScroll(userScrollConnection),
    ) {
        SyncedLyricsSectionContent(
            listState = listState,
            lines = lines,
            currentIndexProvider = currentIndexProvider,
            isFollowButtonVisibleProvider = { isAutoScrollPaused.value },
            onFollowClick = {
                manualScrollSignal.intValue = 0
                isAutoScrollPaused.value = false
            },
            onLineClick = { line ->
                manualScrollSignal.intValue = 0
                isAutoScrollPaused.value = false
                onLineClick(line)
            },
        )
    }
}

@Composable
private fun SyncedAutoScrollEffect(
    listState: LazyListState,
    lines: ImmutableList<UiLyricLine>,
    currentIndexProvider: () -> Int?,
    isPausedProvider: () -> Boolean,
) {
    val scrollAnimationSpec = mMotion.softEffectSpec<Float>()
    LaunchedEffect(listState, lines) {
        val scrollAnimation = Animatable(0f)
        var hasPerformedInitialScroll = false
        snapshotFlow {
            val index = currentIndexProvider()
            val targetIndex = index?.coerceAtLeast(0) ?: 0
            SyncedScrollTarget(
                targetIndex = targetIndex,
                isPaused = isPausedProvider(),
                viewportHeight = listState.layoutInfo.viewportSize.height,
            )
        }
            .distinctUntilChanged()
            .collectLatest { target ->
                if (lines.isEmpty() || target.viewportHeight <= 0) return@collectLatest

                val safeIndex = target.targetIndex.coerceIn(0, lines.lastIndex)
                val targetTopPx = (target.viewportHeight * ActiveLineViewportFraction).roundToInt()

                if (!hasPerformedInitialScroll) {
                    hasPerformedInitialScroll = true
                    listState.scrollToItem(index = safeIndex, scrollOffset = -targetTopPx)
                    return@collectLatest
                }

                if (target.isPaused) return@collectLatest

                val visibleItem = listState.layoutInfo.visibleItemsInfo.firstOrNull {
                    it.index == safeIndex
                }

                if (visibleItem != null) {
                    val desiredOffset = listState.layoutInfo.beforeContentPadding + targetTopPx
                    val delta = (visibleItem.offset - desiredOffset).toFloat()
                    val cannotScrollMore = (delta < 0f && !listState.canScrollBackward) ||
                        (delta > 0f && !listState.canScrollForward)
                    if (abs(delta) > 1f && !cannotScrollMore) {
                        val carriedVelocity = scrollAnimation.velocity
                        scrollAnimation.snapTo(0f)
                        listState.scroll {
                            var previous = 0f
                            scrollAnimation.animateTo(
                                targetValue = delta,
                                animationSpec = scrollAnimationSpec,
                                initialVelocity = carriedVelocity,
                            ) {
                                scrollBy(value - previous)
                                previous = value
                            }
                        }
                    }
                } else {
                    listState.animateScrollToItem(
                        index = safeIndex,
                        scrollOffset = -targetTopPx,
                    )
                }
            }
    }
}

@Composable
private fun SyncedLyricsSectionContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier,
        content = content,
    )

@Composable
private fun BoxScope.SyncedLyricsSectionContent(
    listState: LazyListState,
    lines: ImmutableList<UiLyricLine>,
    currentIndexProvider: () -> Int?,
    isFollowButtonVisibleProvider: () -> Boolean,
    onFollowClick: () -> Unit,
    onLineClick: (UiLyricLine) -> Unit,
) {
    SyncedLyricsList(
        listState = listState,
        lines = lines,
        currentIndexProvider = currentIndexProvider,
        onLineClick = onLineClick,
        modifier = Modifier.fillMaxSize(),
    )
    FollowLyricsFloatingOverlay(
        isVisibleProvider = isFollowButtonVisibleProvider,
        onClick = onFollowClick,
        modifier = Modifier.align(Alignment.BottomCenter),
    )
}

@Composable
private fun SyncedLyricsList(
    listState: LazyListState,
    lines: ImmutableList<UiLyricLine>,
    currentIndexProvider: () -> Int?,
    onLineClick: (UiLyricLine) -> Unit,
    modifier: Modifier = Modifier,
) =
    LyricsListContainer(
        listState = listState,
        verticalSpacing = mDimens.micro4,
        contentPadding = PaddingValues(
            start = mDimens.macro3 - mDimens.micro4,
            end = mDimens.macro3 - mDimens.micro4,
            top = mDimens.macro4 - mDimens.micro3,
            bottom = LyricsBottomTailPadding,
        ),
        modifier = modifier,
    ) {
        itemsIndexed(
            items = lines,
            key = { index, line -> "${index}_${line.startTimeMs}" },
            contentType = { _, line ->
                if (line.text.isBlank()) SyncedInterludeItemType else SyncedLineItemType
            },
        ) { index, line ->
            SyncedLyricLineItem(
                index = index,
                line = line,
                currentIndexProvider = currentIndexProvider,
                onClick = onLineClick,
            )
        }
    }

// =========================================================================
// SYNCED LYRIC LINE ITEM (Slot API: Container + Content)
// =========================================================================

@Composable
private fun SyncedLyricLineItem(
    index: Int,
    line: UiLyricLine,
    currentIndexProvider: () -> Int?,
    onClick: (UiLyricLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusState = rememberDerivedStateOf(index, currentIndexProvider) {
        currentIndexProvider().toSyncedLineStatus(lineIndex = index)
    }

    SyncedLyricLineContainer(
        statusProvider = { statusState.value },
        onClick = { onClick(line) },
        modifier = modifier,
    ) {
        SyncedLyricLineContent(
            text = line.text,
            isActiveProvider = { statusState.value == SyncedLineStatus.Active },
        )
    }
}

@Composable
private fun SyncedLyricLineContainer(
    statusProvider: () -> SyncedLineStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val status = statusProvider()
    val animatedAlpha = animateFloatAsState(
        targetValue = status.targetAlpha,
        animationSpec = mMotion.nonSpatialMediumSpec(),
    )
    val animatedScale = animateFloatAsState(
        targetValue = status.targetScale,
        animationSpec = mMotion.softEffectSpec(),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = animatedAlpha.value
                val scale = animatedScale.value
                scaleX = scale
                scaleY = scale
                transformOrigin = LyricScaleOrigin
            }
            .clip(shape = mShapes.medium)
            .clickable(onClick = onClick)
            .padding(
                horizontal = mDimens.micro4,
                vertical = mDimens.micro3,
            ),
        content = content,
    )
}

@Composable
private fun SyncedLyricLineContent(
    text: String,
    isActiveProvider: () -> Boolean,
) =
    if (text.isBlank()) {
        SyncedInterludeDots(
            isActiveProvider = isActiveProvider,
            modifier = Modifier.padding(vertical = mDimens.micro2),
        )
    } else {
        LyricLineText(text = text)
    }

@Composable
private fun SyncedInterludeDots(
    isActiveProvider: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val isActive = isActiveProvider()
    val dotColor = LyricsTextColor
    val phase = remember { Animatable(0f) }

    LaunchedEffect(isActive) {
        if (isActive) {
            phase.snapTo(0f)
            phase.animateTo(
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = InterludePulseDurationMs,
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
            )
        } else {
            phase.snapTo(0f)
        }
    }

    Spacer(
        modifier = modifier
            .size(
                width = InterludeDotSize * (InterludeDotCount * 2 - 1),
                height = InterludeDotSize * 2,
            )
            .drawBehind {
                val baseRadius = InterludeDotSize.toPx() / 2f
                val step = baseRadius * 3.5f
                val centerY = size.height / 2f
                val currentPhase = phase.value

                for (i in 0 until InterludeDotCount) {
                    val wave = if (isActive) {
                        (sin(currentPhase - i * 0.9f) + 1f) * 0.5f
                    } else {
                        0f
                    }
                    val radiusScale = if (isActive) {
                        InterludeMinDotScale + (1f - InterludeMinDotScale) * wave
                    } else {
                        InterludeMinDotScale
                    }
                    val dotAlpha = if (isActive) {
                        InterludeInactiveDotAlpha + (1f - InterludeInactiveDotAlpha) * wave
                    } else {
                        InterludeInactiveDotAlpha
                    }

                    drawCircle(
                        color = dotColor,
                        radius = baseRadius * radiusScale,
                        center = Offset(
                            x = baseRadius + i * step,
                            y = centerY,
                        ),
                        alpha = dotAlpha,
                    )
                }
            },
    )
}

// =========================================================================
// FOLLOW LYRICS FLOATING PILL (Slot API: Container + Content)
// =========================================================================

@Composable
private fun FollowLyricsFloatingOverlay(
    isVisibleProvider: () -> Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SlideUpVisibility(isVisibleProvider, modifier) {
        FollowLyricsPill(
            onClick = onClick,
            modifier = Modifier.padding(bottom = mDimens.macro2),
        )
    }

@Composable
private fun FollowLyricsPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    FollowLyricsPillContainer(
        onClick = onClick,
        modifier = modifier,
    ) {
        FollowLyricsPillContent()
    }

@Composable
private fun FollowLyricsPillContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = FollowPillColors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.container,
        tonalElevation = mDimens.micro2,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(mDimens.micro3),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onClick)
                    .padding(
                        horizontal = mDimens.macro1,
                        vertical = mDimens.micro4,
                    ),
                content = content,
            )
        }
    }
}

@Composable
private fun FollowLyricsPillContent() {
    val contentColor = LocalContentColor.current
    val style = mTypography.labelLarge.rememberWith {
        copy(fontWeight = FontWeight.SemiBold)
    }

    EchoFlowIcon(
        imageVector = BrokenSolar.VideoAudioSound.Soundwave,
        tint = contentColor,
        modifier = Modifier.size(mDimens.micro8),
    )
    Text(
        text = stringResource(Res.string.lyrics_follow_button_label),
        color = contentColor,
        style = style,
    )
}

// =========================================================================
// SHARED LIST & TYPOGRAPHY COMPONENTS
// =========================================================================

@Composable
private fun LyricsListContainer(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    verticalSpacing: Dp = mDimens.macro1,
    contentPadding: PaddingValues = PaddingValues(
        start = mDimens.macro3,
        end = mDimens.macro3,
        top = mDimens.macro4,
        bottom = LyricsBottomTailPadding,
    ),
    content: LazyListScope.() -> Unit,
) =
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        contentPadding = contentPadding,
        modifier = modifier.lyricsVerticalEdgeFade(fadeColor = LyricsFadeColor),
        content = content,
    )

private fun Modifier.lyricsVerticalEdgeFade(
    fadeColor: Color,
): Modifier =
    drawWithContent {
        drawContent()
        val height = size.height
        if (height <= 0f) return@drawWithContent

        val topFadePx = TopFadeHeight.toPx().coerceAtMost(height / 3f)
        val bottomFadePx = BottomFadeHeight.toPx().coerceAtMost(height / 3f)
        val transparent = fadeColor.copy(alpha = 0f)

        drawRect(
            brush = Brush.verticalGradient(
                0f to fadeColor,
                1f to transparent,
                startY = 0f,
                endY = topFadePx,
            ),
            size = Size(width = size.width, height = topFadePx),
        )

        val bottomStartY = height - bottomFadePx
        drawRect(
            brush = Brush.verticalGradient(
                0f to transparent,
                1f to fadeColor,
                startY = bottomStartY,
                endY = height,
            ),
            topLeft = Offset(x = 0f, y = bottomStartY),
            size = Size(width = size.width, height = bottomFadePx),
        )
    }

@Composable
private fun LyricLineText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val color = LyricsTextColor
    val colorProducer = rememberColorProducer(color)
    val style = mTypography.headlineSmall.rememberWith {
        copy(fontWeight = FontWeight.Bold)
    }

    BasicText(
        text = text,
        style = style,
        color = colorProducer,
        modifier = modifier.fillMaxWidth(),
    )
}

// =========================================================================
// PREVIEWS
// =========================================================================

private val PreviewSyncedLines = persistentListOf(
    UiLyricLine(0L, 4_000L, "Neon reflections on the rain-soaked glass"),
    UiLyricLine(4_000L, 8_500L, "Counting the headlights as the midnight cars pass"),
    UiLyricLine(8_500L, 12_000L, ""),
    UiLyricLine(12_000L, 16_500L, "Hold onto the static till the signal clears"),
    UiLyricLine(16_500L, 21_000L, "Echoes in the skyline washing out the years"),
    UiLyricLine(21_000L, 25_500L, "Turn the dial higher till the speakers shake"),
    UiLyricLine(25_500L, 30_000L, "Every little rhythm is a vow we make"),
)

private const val PreviewPlainLyricsText = """Neon reflections on the rain-soaked glass
Counting the headlights as the midnight cars pass

Hold onto the static till the signal clears
Echoes in the skyline washing out the years
Turn the dial higher till the speakers shake
Every little rhythm is a vow we make"""

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetSyncedPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.Synced(lines = PreviewSyncedLines) },
            currentLineIndexProvider = { 3 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetPlainPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.Plain(PreviewPlainLyricsText) },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetLoadingPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.Loading },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetTrackNotSelectedPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.TrackNotSelected },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetErrorPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.Error },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetInstrumentalPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.Instrumental },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }

@Composable
@EchoFlowScreenPreview
private fun LyricsSheetNotFoundPreview() =
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = mColors.surfaceContainerLow),
    ) {
        LyricsSheetContent(
            lyricsProvider = { UiTrackLyrics.NotFound },
            currentLineIndexProvider = { -1 },
            dispatchIntent = {},
        )
    }
