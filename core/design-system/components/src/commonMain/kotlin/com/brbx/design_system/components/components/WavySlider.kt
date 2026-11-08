package com.brbx.design_system.components.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.util.lerp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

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
    updateIntervalMs: Long = 900L,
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

    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isDragged by resolvedInteractionSource.collectIsDraggedAsState()
    val isPressed by resolvedInteractionSource.collectIsPressedAsState()
    var isUserDragging by remember { mutableStateOf(false) }
    val isInteracting = isDragged || isPressed || isUserDragging

    val thumbInteractionFractionState = animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = mMotion.slowSpatialSpec(),
    )
    val waveAmplitudeState = animateFloatAsState(
        targetValue = if (enabled && isWaveAnimated && !isInteracting) 1f else 0f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
    )

    var sliderValue by remember {
        mutableFloatStateOf(valueRange.start)
    }
    val renderedNormalizedProgress = remember {
        mutableFloatStateOf(0f)
    }

    LaunchedEffect(isInteracting, enabled, valueRange, updateIntervalMs) {
        if (isInteracting) return@LaunchedEffect

        val initialRaw = currentValueProvider().coerceIn(valueRange.start, valueRange.endInclusive)
        val initialNormalized = initialRaw.normalize(valueRange)
        sliderValue = initialRaw
        renderedNormalizedProgress.floatValue = initialNormalized

        val animatable = Animatable(initialNormalized)
        val pollDelayMs = updateIntervalMs.coerceAtLeast(16L)

        while (isActive) {
            val rawValue = currentValueProvider()
            val clamped = rawValue.coerceIn(valueRange.start, valueRange.endInclusive)
            val targetNormalized = clamped.normalize(valueRange)
            sliderValue = clamped

            if (!enabled || updateIntervalMs <= 0L || abs(animatable.value - targetNormalized) <= 0.0001f) {
                renderedNormalizedProgress.floatValue = targetNormalized
                animatable.snapTo(targetNormalized)
                delay(pollDelayMs.milliseconds)
            } else {
                animatable.animateTo(
                    targetValue = targetNormalized,
                    animationSpec = tween(
                        durationMillis = updateIntervalMs.toInt(),
                        easing = LinearEasing,
                    ),
                ) {
                    renderedNormalizedProgress.floatValue = value
                }
            }
        }
    }

    val containerHeight = max(
        WavyProgressIndicatorDefaults.LinearContainerHeight,
        max(thumbRadius * 2, interactingThumbHeight),
    )

    val amplitudeProvider = remember(waveAmplitudeState) {
        { progress: Float -> if (progress > 0f) waveAmplitudeState.value else 0f }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight),
        contentAlignment = Alignment.Center,
    ) {
        WavySliderTouchOverlay(
            sliderValue = sliderValue,
            enabled = enabled,
            valueRange = valueRange,
            containerHeight = containerHeight,
            interactionSource = resolvedInteractionSource,
            onValueChange = { newValue ->
                isUserDragging = true
                sliderValue = newValue
                renderedNormalizedProgress.floatValue = newValue.normalize(valueRange)
                currentOnValueChange(newValue)
            },
            onValueChangeFinished = {
                currentOnValueChangeFinished?.invoke()
                isUserDragging = false
            },
        )

        LinearWavyProgressIndicator(
            progress = { renderedNormalizedProgress.floatValue },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = safeTrackEdgePadding),
            color = activeTrackColor,
            trackColor = inactiveTrackColor,
            stroke = trackStroke,
            trackStroke = trackStroke,
            gapSize = thumbRadius + 4.dp,
            stopSize = 3.dp,
            amplitude = amplitudeProvider,
            wavelength = wavelength,
            waveSpeed = waveSpeed,
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSliderThumb(
                progress = renderedNormalizedProgress.floatValue,
                interactionFraction = thumbInteractionFractionState.value,
                thumbRadiusPx = thumbRadiusPx,
                strokeWidthPx = strokeWidthPx,
                interactingThumbHeightPx = interactingThumbHeightPx,
                trackEdgePaddingPx = trackEdgePaddingPx,
                color = thumbColor,
            )
        }
    }
}

@Composable
private fun WavySliderTouchOverlay(
    sliderValue: Float,
    enabled: Boolean,
    valueRange: ClosedFloatingPointRange<Float>,
    containerHeight: Dp,
    interactionSource: MutableInteractionSource,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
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
        onValueChangeFinished = onValueChangeFinished,
        modifier = Modifier
            .fillMaxWidth()
            .height(containerHeight),
        enabled = enabled,
        valueRange = valueRange,
        interactionSource = interactionSource,
        colors = transparentSliderColors,
    )
}

private fun DrawScope.drawSliderThumb(
    progress: Float,
    interactionFraction: Float,
    thumbRadiusPx: Float,
    strokeWidthPx: Float,
    interactingThumbHeightPx: Float,
    trackEdgePaddingPx: Float,
    color: Color,
) {
    val edgePaddingPx = trackEdgePaddingPx.coerceIn(0f, size.width / 2f)
    val trackWidth = (size.width - edgePaddingPx * 2f).coerceAtLeast(0f)

    val currentWidth = lerp(thumbRadiusPx * 2f, strokeWidthPx * 1.2f, interactionFraction)
    val currentHeight = lerp(thumbRadiusPx * 2f, interactingThumbHeightPx, interactionFraction)

    val rawThumbX = edgePaddingPx + trackWidth * progress
    val halfWidth = (currentWidth / 2f).coerceAtMost(size.width / 2f)
    val thumbX = rawThumbX.coerceIn(halfWidth, size.width - halfWidth)

    drawRoundRect(
        color = color,
        topLeft = Offset(
            x = thumbX - currentWidth / 2f,
            y = (size.height - currentHeight) / 2f,
        ),
        size = Size(currentWidth, currentHeight),
        cornerRadius = CornerRadius(currentWidth / 2f),
    )
}

private fun Float.normalize(range: ClosedFloatingPointRange<Float>): Float {
    val span = range.endInclusive - range.start
    if (span <= 0f) return 0f
    return ((this.coerceIn(range.start, range.endInclusive) - range.start) / span).coerceIn(0f, 1f)
}

@Composable
@EchoFlowPreview
private fun WavySliderPreview() =
    WavySlider(
        onValueChange = {},
        valueProvider = { 0.5f },
    )