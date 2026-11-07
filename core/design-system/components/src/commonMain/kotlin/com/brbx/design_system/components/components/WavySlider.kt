package com.brbx.design_system.components.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.util.lerp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.roundToInt

private class TimestampHolder(var nanos: Long = 0L)

@Composable
fun WavySlider(
    valueProvider: () -> Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    activeTrackColor: Color = mColors.primary,
    inactiveTrackColor: Color = mColors.surfaceVariant,
    thumbColor: Color = mColors.primary,
    isWaveAnimated: Boolean = true,
    strokeWidth: Dp = 5.dp,
    thumbRadius: Dp = 8.dp,
    interactingThumbHeight: Dp = 24.dp,
    trackEdgePadding: Dp = thumbRadius,
    wavelength: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength,
    waveSpeed: Dp = WavyProgressIndicatorDefaults.LinearDeterminateWavelength / 2f,
    semanticsLabel: String? = null,
    semanticsProgressStep: Float = 0.01f,
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentValueProvider by rememberUpdatedState(valueProvider)

    val density = LocalDensity.current
    val strokeWidthPx = with(density) { strokeWidth.toPx() }
    val thumbRadiusPx = with(density) { thumbRadius.toPx() }
    val safeTrackEdgePadding = trackEdgePadding.coerceAtLeast(0.dp)
    val trackEdgePaddingPx = with(density) { safeTrackEdgePadding.toPx() }
    val interactingThumbHeightPx = with(density) { interactingThumbHeight.toPx() }

    val trackStroke = remember(strokeWidthPx) {
        Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    }

    val rangeSpan = valueRange.endInclusive - valueRange.start
    val safeSemanticsStep = semanticsProgressStep.coerceIn(0.005f, 0.25f)

    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isDragged by resolvedInteractionSource.collectIsDraggedAsState()
    val isPressed by resolvedInteractionSource.collectIsPressedAsState()
    val isInteracting = isDragged || isPressed

    val thumbInteractionFractionState = animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = mMotion.slowSpatialSpec(),
    )
    val waveAmplitudeState = animateFloatAsState(
        targetValue = if (enabled && isWaveAnimated && !isInteracting) 1f else 0f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
    )

    val renderedNormalizedProgress = remember {
        val initialClamped = valueProvider().coerceIn(valueRange.start, valueRange.endInclusive)
        val initialNorm = if (rangeSpan == 0f) 0f else ((initialClamped - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
        mutableFloatStateOf(initialNorm)
    }
    val lastUpdateTimestamp = remember { TimestampHolder() }

    LaunchedEffect(isInteracting, enabled, valueRange.start, valueRange.endInclusive) {
        snapshotFlow {
            val clamped = currentValueProvider().coerceIn(valueRange.start, valueRange.endInclusive)
            if (rangeSpan == 0f) {
                0f
            } else {
                ((clamped - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
            }
        }.collectLatest { normalizedValue ->
            if (!enabled || isInteracting) {
                renderedNormalizedProgress.floatValue = normalizedValue
                lastUpdateTimestamp.nanos = System.nanoTime()
                return@collectLatest
            }

            val nowNanos = System.nanoTime()
            val intervalMs = if (lastUpdateTimestamp.nanos == 0L) {
                180L
            } else {
                ((nowNanos - lastUpdateTimestamp.nanos) / 1_000_000L).coerceAtLeast(1L)
            }
            lastUpdateTimestamp.nanos = nowNanos

            val start = renderedNormalizedProgress.floatValue
            if (abs(start - normalizedValue) <= 0.0001f) {
                renderedNormalizedProgress.floatValue = normalizedValue
                return@collectLatest
            }

            val durationNanos = (intervalMs * 900_000L).coerceAtLeast(1_000_000L)
            var startFrameNanos = 0L
            while (this@LaunchedEffect.isActive) {
                val frameNanos = withFrameNanos { it }
                if (startFrameNanos == 0L) startFrameNanos = frameNanos
                val elapsedNanos = (frameNanos - startFrameNanos).coerceAtLeast(0L)
                val fraction = (elapsedNanos.toDouble() / durationNanos.toDouble())
                    .toFloat()
                    .coerceIn(0f, 1f)
                renderedNormalizedProgress.floatValue = lerp(start, normalizedValue, fraction)
                if (fraction >= 1f) break
            }
            renderedNormalizedProgress.floatValue = normalizedValue
        }
    }

    val containerHeight = max(
        WavyProgressIndicatorDefaults.LinearContainerHeight,
        max(thumbRadius * 2, interactingThumbHeight)
    )

    val amplitudeProvider = remember(waveAmplitudeState) {
        { progress: Float -> if (progress > 0f) waveAmplitudeState.value else 0f }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight),
        contentAlignment = Alignment.Center
    ) {
        WavySliderTouchOverlay(
            valueProvider = currentValueProvider,
            isInteracting = isInteracting,
            enabled = enabled,
            valueRange = valueRange,
            rangeSpan = rangeSpan,
            safeSemanticsStep = safeSemanticsStep,
            semanticsLabel = semanticsLabel,
            containerHeight = containerHeight,
            interactionSource = resolvedInteractionSource,
            onValueChange = { currentOnValueChange(it) },
            onValueChangeFinished = { currentOnValueChangeFinished?.invoke() },
        )

        LinearWavyProgressIndicator(
            progress = { renderedNormalizedProgress.floatValue },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = safeTrackEdgePadding)
                .clearAndSetSemantics { },
            color = activeTrackColor,
            trackColor = inactiveTrackColor,
            stroke = trackStroke,
            trackStroke = trackStroke,
            gapSize = thumbRadius + 4.dp,
            stopSize = 3.dp,
            amplitude = amplitudeProvider,
            wavelength = wavelength,
            waveSpeed = waveSpeed
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val edgePaddingPx = trackEdgePaddingPx.coerceIn(0f, size.width / 2f)
            val trackEnd = size.width - edgePaddingPx
            val trackWidth = (trackEnd - edgePaddingPx).coerceAtLeast(0f)

            val interactionFraction = thumbInteractionFractionState.value
            val renderedProgress = renderedNormalizedProgress.floatValue

            val currentWidth = lerp(thumbRadiusPx * 2f, strokeWidthPx * 1.2f, interactionFraction)
            val currentHeight = lerp(thumbRadiusPx * 2f, interactingThumbHeightPx, interactionFraction)

            val rawThumbX = edgePaddingPx + trackWidth * renderedProgress
            val minThumbCenter = (currentWidth / 2f).coerceAtMost(size.width / 2f)
            val maxThumbCenter = (size.width - currentWidth / 2f).coerceAtLeast(minThumbCenter)
            val thumbX = rawThumbX.coerceIn(minThumbCenter, maxThumbCenter)
            val thumbY = size.height / 2f

            drawRoundRect(
                color = thumbColor,
                topLeft = Offset(
                    x = thumbX - currentWidth / 2f,
                    y = thumbY - currentHeight / 2f
                ),
                size = Size(currentWidth, currentHeight),
                cornerRadius = CornerRadius(currentWidth / 2f)
            )
        }
    }
}

@Composable
private fun WavySliderTouchOverlay(
    valueProvider: () -> Float,
    isInteracting: Boolean,
    enabled: Boolean,
    valueRange: ClosedFloatingPointRange<Float>,
    rangeSpan: Float,
    safeSemanticsStep: Float,
    semanticsLabel: String?,
    containerHeight: Dp,
    interactionSource: MutableInteractionSource,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val quantizedSliderValue by remember(valueProvider, valueRange, rangeSpan, safeSemanticsStep) {
        derivedStateOf {
            val clamped = valueProvider().coerceIn(valueRange.start, valueRange.endInclusive)
            val norm = if (rangeSpan == 0f) 0f else ((clamped - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
            val quantizedNorm = ((norm / safeSemanticsStep).roundToInt() * safeSemanticsStep).coerceIn(0f, 1f)
            valueRange.start + quantizedNorm * rangeSpan
        }
    }

    val sliderValue = if (isInteracting) {
        valueProvider().coerceIn(valueRange.start, valueRange.endInclusive)
    } else {
        quantizedSliderValue
    }

    val transparentSliderColors = SliderDefaults.colors(
        thumbColor = Color.Transparent,
        activeTrackColor = Color.Transparent,
        inactiveTrackColor = Color.Transparent,
        disabledThumbColor = Color.Transparent,
        disabledActiveTrackColor = Color.Transparent,
        disabledInactiveTrackColor = Color.Transparent,
    )

    Slider(
        value = sliderValue,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(containerHeight)
            .clearAndSetSemantics {
                if (!semanticsLabel.isNullOrBlank()) {
                    contentDescription = semanticsLabel
                }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = quantizedSliderValue,
                    range = valueRange,
                    steps = 0
                )
                if (enabled) {
                    setProgress { requested ->
                        val coerced = requested.coerceIn(valueRange.start, valueRange.endInclusive)
                        onValueChange(coerced)
                        onValueChangeFinished()
                        true
                    }
                }
            },
        enabled = enabled,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        interactionSource = interactionSource,
        colors = transparentSliderColors,
    )
}

@Composable
@EchoFlowPreview
private fun WavySliderPreview() =
    WavySlider(
        onValueChange = {},
        valueProvider = { 0.5f }
    )