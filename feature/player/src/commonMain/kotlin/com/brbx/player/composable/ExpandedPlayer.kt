package com.brbx.player.composable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout. aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.components.EchoFlowRemoteImage
import com.brbx.design_system.components.components.EllipsedText
import com.brbx.design_system.components.components.MarqueeText
import com.brbx.design_system.theme.gFlexFontFamily
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography
import com.brbx.feature_common.utils.CommonText
import com.brbx.feature_common.utils.asString
import com.brbx.feature_common.utils.raw
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.bold.VideoAudioSound
import dev.chiksmedina.solar.bold.videoaudiosound.Pause
import dev.chiksmedina.solar.bold.videoaudiosound.Play
import dev.chiksmedina.solar.bold.videoaudiosound.SkipNext
import dev.chiksmedina.solar.bold.videoaudiosound.SkipPrevious
import kotlin.math.roundToInt

// TODO: Заменить или синхронизировать со своей доменной моделью состояния экрана плеера
@Immutable
data class ExpandedPlayerState(
    val currentTrack: PlayerTrack,
    val audioMetadata: String = "44.1 kHz • 64 kbps • MP3",
    val durationFormatted: String = "02:04",
    val isPlaying: Boolean = false,
    val isShuffleEnabled: Boolean = false,
    val isRepeatEnabled: Boolean = false,
    val isFavorite: Boolean = false,
)

@Composable
fun ExpandedPlayer(
    state: ExpandedPlayerState,
    progressProvider: () -> Float, // 0f..1f — чтение отложено до фаз layout/draw
    currentTimeProvider: () -> String, // Чтение изолировано в листовом компоненте времени
    onCollapseClick: () -> Unit,
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
    onLyricsClick: () -> Unit,
    dispatchIntent: (PlayerIntent) -> Unit,
    modifier: Modifier = Modifier,
) =
    ExpandedPlayerContainer(modifier = modifier) {
        TopPlayerBar(
            onCollapseClick = onCollapseClick,
            onOutputDeviceClick = onOutputDeviceClick,
            onQueueClick = onQueueClick,
        )
        Spacer(modifier = Modifier.height(mDimens.macro2))
        TrackArtwork(
            poster = state.currentTrack.poster,
            isPlaying = state.isPlaying,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(mDimens.macro3))
        TrackHeader(
            title = state.currentTrack.title,
            author = state.currentTrack.author,
            onLyricsClick = onLyricsClick,
        )
        Spacer(modifier = Modifier.height(mDimens.macro1))
        SeekBarSection(
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            audioMetadata = state.audioMetadata,
            durationFormatted = state.durationFormatted,
            onSeek = { progress ->
                // TODO: Подставить свой PlayerIntent для перемотки (например, PlayerIntent.Seek.To(progress))
            },
        )
        Spacer(modifier = Modifier.weight(1f))
        MainPlaybackControls(
            isPlaying = state.isPlaying,
            onPreviousClick = { dispatchIntent(PlayerIntent.Seek.SkipToPrevious) },
            onPlayPauseClick = { dispatchIntent(PlayerIntent.TogglePlaying) },
            onNextClick = { dispatchIntent(PlayerIntent.Seek.SkipToNext) },
        )
        Spacer(modifier = Modifier.weight(1f))
        SecondaryControlsBar(
            isShuffleEnabled = state.isShuffleEnabled,
            isRepeatEnabled = state.isRepeatEnabled,
            isFavorite = state.isFavorite,
            onShuffleClick = {
                // TODO: dispatchIntent(PlayerIntent.ToggleShuffle)
            },
            onRepeatClick = {
                // TODO: dispatchIntent(PlayerIntent.ToggleRepeat)
            },
            onFavoriteClick = {
                // TODO: dispatchIntent(PlayerIntent.ToggleFavorite)
            },
        )
    }

@Composable
private fun ExpandedPlayerContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(mColors.surface)
            .padding(
                horizontal = mDimens.macro2,
                vertical = mDimens.micro8,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurface) {
            content()
        }
    }

// =========================================================================
// TOP BAR (Кнопка сворачивания, заголовок, сдвоенные кнопки устройств/очереди)
// =========================================================================

@Composable
private fun TopPlayerBar(
    onCollapseClick: () -> Unit,
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TopPlayerBarContainer(modifier = modifier) {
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        modifier = modifier.fillMaxWidth(),
    ) {
        content()
    }

@Composable
private fun RowScope.TopPlayerBarContent(
    onCollapseClick: () -> Unit,
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
) {
    SurfaceCircleIconButton(
        // TODO: Подставить иконку стрелки вниз (например, LinearSolar.Arrows.AltArrowDown)
        imageVector = null,
        onClick = onCollapseClick,
    )
    TopBarTitle(
        // TODO: Вынести в строковые ресурсы
        text = "Сейчас играет",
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
    TopBarActionGroupContainer(modifier = modifier) {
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro1),
        modifier = modifier,
    ) {
        content()
    }

@Composable
private fun TopBarActionGroupContent(
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit,
) {
    val leftPillShape = RoundedCornerShape(
        topStart = CornerSize(50),
        bottomStart = CornerSize(50),
        topEnd = CornerSize(mShapes.smallRadius),
        bottomEnd = CornerSize(mShapes.smallRadius),
    )
    val rightPillShape = RoundedCornerShape(
        topStart = CornerSize(mShapes.smallRadius),
        bottomStart = CornerSize(mShapes.smallRadius),
        topEnd = CornerSize(50),
        bottomEnd = CornerSize(50),
    )

    SegmentedIconButton(
        // TODO: Подставить иконку выбора аудиоустройства (динамик/телефон)
        imageVector = null,
        shape = leftPillShape,
        onClick = onOutputDeviceClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
    SegmentedIconButton(
        // TODO: Подставить иконку очереди воспроизведения (Playlist)
        imageVector = null,
        shape = rightPillShape,
        onClick = onQueueClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
}

// =========================================================================
// ARTWORK (Обложка с анимацией масштаба в фазе отрисовки)
// =========================================================================

@Composable
private fun TrackArtwork(
    poster: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) =
    TrackArtworkContainer(
        isPlaying = isPlaying,
        modifier = modifier,
    ) {
        TrackArtworkContent(poster = poster)
    }

@Composable
private fun TrackArtworkContainer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.94f,
        animationSpec = mMotion.mediumSpatialSpec(),
        label = "ArtworkScale",
    )

    val shape = mShapes.extraLarge
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .graphicsLayer {
                // Чтение анимации в drawing phase — без рекомпозиции
                scaleX = scale
                scaleY = scale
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
) {
    EchoFlowRemoteImage(
        model = poster,
        modifier = Modifier.fillMaxSize(),
    )
}

// =========================================================================
// TRACK HEADER (Название, автор, кнопка текста песни)
// =========================================================================

@Composable
private fun TrackHeader(
    title: String,
    author: CommonText,
    onLyricsClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    TrackHeaderContainer(modifier = modifier) {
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
        modifier = modifier.fillMaxWidth(),
    ) {
        content()
    }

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
        // TODO: Подставить иконку текста песни (Lyrics)
        imageVector = null,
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
// SEEK BAR & METADATA (Ползунок в фазах Layout/Draw, время и бейдж кодека)
// =========================================================================

@Composable
private fun SeekBarSection(
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    audioMetadata: String,
    durationFormatted: String,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) =
    SeekBarSectionContainer(modifier = modifier) {
        SeekBarSectionContent(
            progressProvider = progressProvider,
            currentTimeProvider = currentTimeProvider,
            audioMetadata = audioMetadata,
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
        verticalArrangement = Arrangement.spacedBy(mDimens.micro4),
        modifier = modifier.fillMaxWidth(),
    ) {
        content()
    }

@Composable
private fun SeekBarSectionContent(
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    audioMetadata: String,
    durationFormatted: String,
    onSeek: (Float) -> Unit,
) {
    PhasedSeekBar(
        progressProvider = progressProvider,
        onSeek = onSeek,
        modifier = Modifier.fillMaxWidth(),
    )
    SeekBarLabelsRow(
        currentTimeProvider = currentTimeProvider,
        audioMetadata = audioMetadata,
        durationFormatted = durationFormatted,
    )
}

/**
 * Кастомный SeekBar:
 * - Полоса прогресса и точка на конце рисуются в фазе Draw ([drawWithCache]).
 * - Позиция ползунка (Thumb) вычисляется в фазе Layout ([layout]).
 * Изменение progressProvider() вызывает 0 рекомпозиций.
 */
@Composable
private fun PhasedSeekBar(
    progressProvider: () -> Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) =
    PhasedSeekBarContainer(
        progressProvider = progressProvider,
        onSeek = onSeek,
        modifier = modifier,
    ) {
        PhasedSeekBarThumb(progressProvider = progressProvider)
    }

@Composable
private fun PhasedSeekBarContainer(
    progressProvider: () -> Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    thumb: @Composable () -> Unit,
) {
    val activeTrackColor = mColors.primary
    val inactiveTrackColor = mColors.surfaceContainerHighest
    val trackHeight = mDimens.micro3
    val endDotRadius = mDimens.micro1

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .height(mDimens.macro2)
            .pointerInput(onSeek) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
            .pointerInput(onSeek) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
            .drawWithCache {
                val strokeWidthPx = trackHeight.toPx()
                val dotRadiusPx = endDotRadius.toPx()
                val centerY = size.height / 2f

                onDrawBehind {
                    val progress = progressProvider().coerceIn(0f, 1f)
                    val activeEndX = size.width * progress

                    // Неактивная часть дорожки
                    drawLine(
                        color = inactiveTrackColor,
                        start = Offset(0f, centerY),
                        end = Offset(size.width, centerY),
                        strokeWidth = strokeWidthPx,
                        cap = StrokeCap.Round,
                    )

                    // Активная часть дорожки
                    if (progress > 0f) {
                        drawLine(
                            color = activeTrackColor,
                            start = Offset(0f, centerY),
                            end = Offset(activeEndX, centerY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Точка в конце трека (как на скриншоте)
                    drawCircle(
                        color = activeTrackColor,
                        radius = dotRadiusPx,
                        center = Offset(size.width - dotRadiusPx * 2f, centerY),
                    )
                }
            },
    ) {
        thumb()
    }
}

@Composable
private fun PhasedSeekBarThumb(
    progressProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val thumbColor = mColors.primary
    Spacer(
        modifier = modifier
            .size(mDimens.micro8)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val parentWidth = constraints.maxWidth
                layout(parentWidth, placeable.height) {
                    val progress = progressProvider().coerceIn(0f, 1f)
                    val maxOffset = (parentWidth - placeable.width).coerceAtLeast(0)
                    val xOffset = (maxOffset * progress).roundToInt()
                    placeable.placeRelative(x = xOffset, y = 0)
                }
            }
            .drawBehind {
                drawCircle(color = thumbColor)
            },
    )
}

@Composable
private fun SeekBarLabelsRow(
    currentTimeProvider: () -> String,
    audioMetadata: String,
    durationFormatted: String,
    modifier: Modifier = Modifier,
) =
    SeekBarLabelsRowContainer(modifier = modifier) {
        SeekBarLabelsRowContent(
            currentTimeProvider = currentTimeProvider,
            audioMetadata = audioMetadata,
            durationFormatted = durationFormatted,
        )
    }

@Composable
private fun SeekBarLabelsRowContainer(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        content()
    }

@Composable
private fun SeekBarLabelsRowContent(
    currentTimeProvider: () -> String,
    audioMetadata: String,
    durationFormatted: String,
) {
    CurrentTimeLabel(currentTimeProvider = currentTimeProvider)
    AudioMetadataBadge(metadata = audioMetadata)
    TimeText(text = durationFormatted)
}

/**
 * Изолированная область рекомпозиции только для текста текущего времени.
 */
@Composable
private fun CurrentTimeLabel(
    currentTimeProvider: () -> String,
) {
    TimeText(text = currentTimeProvider())
}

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

@Composable
private fun AudioMetadataBadge(
    metadata: String,
    modifier: Modifier = Modifier,
) =
    AudioMetadataBadgeContainer(modifier = modifier) {
        AudioMetadataBadgeContent(metadata = metadata)
    }

@Composable
private fun AudioMetadataBadgeContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(mColors.surfaceContainerHigh)
            .padding(
                horizontal = mDimens.micro6,
                vertical = mDimens.micro2,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurfaceVariant) {
            content()
        }
    }

@Composable
private fun AudioMetadataBadgeContent(
    metadata: String,
) {
    val contentColor = LocalContentColor.current
    EllipsedText(
        text = metadata,
        color = ColorProducer { contentColor },
        style = mTypography.labelSmall.copy(
            fontFamily = gFlexFontFamily(),
        ),
    )
}

// =========================================================================
// MAIN PLAYBACK CONTROLS (Крупные кнопки Previous, Play/Pause, Next)
// =========================================================================

@Composable
private fun MainPlaybackControls(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    MainPlaybackControlsContainer(modifier = modifier) {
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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro8),
        modifier = modifier,
    ) {
        content()
    }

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
        onClick = onClick,
        modifier = modifier,
    ) {
        LargePlayPauseButtonContent(isPlaying = isPlaying)
    }

@Composable
private fun LargePlayPauseButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = mMotion.pressGestureSpec(),
        label = "PlayPausePressScale",
    )

    // Размер ~88.dp (macro8 + macro6)
    val buttonSize = mDimens.macro8 + mDimens.macro6

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shape = CircleShape
                clip = true
            }
            .background(mColors.tertiaryContainer)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onTertiaryContainer) {
            content()
        }
    }
}

@Composable
private fun LargePlayPauseButtonContent(
    isPlaying: Boolean,
) =
    EchoFlowIcon(
        imageVector = if (isPlaying) BoldSolar.VideoAudioSound.Pause else BoldSolar.VideoAudioSound.Play,
        tint = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro3),
    )

@Composable
private fun LargeStepButton(
    imageVector: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    LargeStepButtonContainer(
        onClick = onClick,
        modifier = modifier,
    ) {
        LargeStepButtonContent(imageVector = imageVector)
    }

@Composable
private fun LargeStepButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = mMotion.pressGestureSpec(),
        label = "StepButtonPressScale",
    )

    val buttonSize = mDimens.macro8 + mDimens.macro6

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shape = CircleShape
                clip = true
            }
            .background(mColors.primaryContainer)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onPrimaryContainer) {
            content()
        }
    }
}

@Composable
private fun LargeStepButtonContent(
    imageVector: ImageVector,
) =
    EchoFlowIcon(
        imageVector = imageVector,
        tint = LocalContentColor.current,
        modifier = Modifier.size(mDimens.macro2),
    )

// =========================================================================
// SECONDARY CONTROLS BAR (Нижняя капсула: Shuffle, Repeat, Favorite)
// =========================================================================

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
    SecondaryControlsBarContainer(modifier = modifier) {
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
        CompositionLocalProvider(LocalContentColor provides mColors.onSurface) {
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
    val startSegmentShape = RoundedCornerShape(
        topStart = CornerSize(50),
        bottomStart = CornerSize(50),
        topEnd = CornerSize(mShapes.smallRadius),
        bottomEnd = CornerSize(mShapes.smallRadius),
    )
    val middleSegmentShape = mShapes.small
    val endSegmentShape = RoundedCornerShape(
        topStart = CornerSize(mShapes.smallRadius),
        bottomStart = CornerSize(mShapes.smallRadius),
        topEnd = CornerSize(50),
        bottomEnd = CornerSize(50),
    )

    val itemModifier = Modifier.size(
        width = mDimens.macro8 + mDimens.macro3,
        height = mDimens.macro8,
    )

    SecondaryToggleSegment(
        // TODO: Подставить иконку Shuffle (например, LinearSolar.VideoAudioSound.Shuffle)
        imageVector = null,
        isSelected = isShuffleEnabled,
        shape = startSegmentShape,
        onClick = onShuffleClick,
        modifier = itemModifier,
    )
    SecondaryToggleSegment(
        // TODO: Подставить иконку Repeat (например, LinearSolar.VideoAudioSound.Repeat)
        imageVector = null,
        isSelected = isRepeatEnabled,
        shape = middleSegmentShape,
        onClick = onRepeatClick,
        modifier = itemModifier,
    )
    SecondaryToggleSegment(
        // TODO: Подставить иконку Heart / Favorite
        imageVector = null,
        isSelected = isFavorite,
        shape = endSegmentShape,
        onClick = onFavoriteClick,
        modifier = itemModifier,
    )
}

@Composable
private fun SecondaryToggleSegment(
    imageVector: ImageVector?,
    isSelected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SecondaryToggleSegmentContainer(
        isSelected = isSelected,
        shape = shape,
        onClick = onClick,
        modifier = modifier,
    ) {
        IconOrPlaceholderContent(imageVector = imageVector)
    }

@Composable
private fun SecondaryToggleSegmentContainer(
    isSelected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) mColors.secondaryContainer else mColors.surfaceContainerHigh,
        animationSpec = mMotion.nonSpatialFastSpec(),
        label = "SegmentBgColor",
    )
    val contentColor = if (isSelected) mColors.onSecondaryContainer else mColors.onSurface

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            // Чтение анимированного цвета внутри drawBehind — без рекомпозиции при смене кадра
            .drawBehind { drawRect(color = containerColor) }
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
    imageVector: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SurfaceCircleIconButtonContainer(
        onClick = onClick,
        modifier = modifier,
    ) {
        IconOrPlaceholderContent(imageVector = imageVector)
    }

@Composable
private fun SurfaceCircleIconButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(mDimens.macro7)
            .clip(CircleShape)
            .background(mColors.surfaceContainerHigh)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurface) {
            content()
        }
    }

@Composable
private fun SegmentedIconButton(
    imageVector: ImageVector?,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) =
    SegmentedIconButtonContainer(
        shape = shape,
        onClick = onClick,
        modifier = modifier,
    ) {
        IconOrPlaceholderContent(imageVector = imageVector)
    }

@Composable
private fun SegmentedIconButtonContainer(
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(mColors.surfaceContainerHigh)
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides mColors.onSurface) {
            content()
        }
    }

@Composable
private fun IconOrPlaceholderContent(
    imageVector: ImageVector?,
) {
    if (imageVector != null) {
        EchoFlowIcon(
            imageVector = imageVector,
            tint = LocalContentColor.current,
            modifier = Modifier.size(mDimens.macro1),
        )
    } else {
        // TODO: Удалить placeholder после подстановки всех Solar-иконок
        val tint = LocalContentColor.current
        Spacer(
            modifier = Modifier
                .size(mDimens.micro8)
                .drawBehind {
                    drawCircle(color = tint.copy(alpha = 0.5f))
                },
        )
    }
}

// =========================================================================
// PREVIEW
// =========================================================================

@EchoFlowPreview
@Composable
private fun ExpandedPlayerPreview() =
    ExpandedPlayer(
        state = ExpandedPlayerState(
            currentTrack = PlayerTrack(
                poster = "",
                title = "FREE-FOR-PROFIT_-PI",
                author = raw("<unknown>"),
            ),
            audioMetadata = "44.1 kHz • 64 kbps • MP3",
            durationFormatted = "02:04",
            isPlaying = false,
            isShuffleEnabled = false,
            isRepeatEnabled = false,
            isFavorite = false,
        ),
        progressProvider = { 0.02f },
        currentTimeProvider = { "00:01" },
        onCollapseClick = {},
        onOutputDeviceClick = {},
        onQueueClick = {},
        onLyricsClick = {},
        dispatchIntent = {},
    )