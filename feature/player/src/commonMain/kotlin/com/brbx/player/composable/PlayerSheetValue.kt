package com.brbx.player.composable

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PlayerSheetValue {
    Collapsed,
    Expanded,
}

@Stable
class PlayerSheetState(
    initialValue: PlayerSheetValue = PlayerSheetValue.Collapsed,
    private val coroutineScope: CoroutineScope,
    private val animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    ),
) {
    private var _progress by mutableFloatStateOf(
        if (initialValue == PlayerSheetValue.Expanded) 1f else 0f
    )
    private var settleJob: Job? = null

    internal var dragRangePx: Float = 1f

    /**
     * Прогресс открытия плеера: 0f — свернут, 1f — развернут.
     * Чтение внутри layout / draw / graphicsLayer не вызывает рекомпозицию.
     */
    val progress: Float
        get() = _progress

    val isExpanded: Boolean
        get() = _progress > 0.5f

    internal val draggableState = DraggableState { deltaPx ->
        val range = dragRangePx.coerceAtLeast(1f)
        _progress = (_progress - deltaPx / range).coerceIn(0f, 1f)
    }

    internal fun onDragStarted() {
        settleJob?.cancel()
    }

    internal fun onDragStopped(velocityPxPerSec: Float) {
        val range = dragRangePx.coerceAtLeast(1f)
        val velocityProgress = -velocityPxPerSec / range

        val targetValue = when {
            velocityProgress > FlingVelocityThreshold -> 1f
            velocityProgress < -FlingVelocityThreshold -> 0f
            _progress > PositionalThreshold -> 1f
            else -> 0f
        }
        animateTo(targetValue, velocityProgress)
    }

    fun expand() = animateTo(1f)

    fun collapse() = animateTo(0f)

    fun toggle() = if (isExpanded) collapse() else expand()

    private fun animateTo(target: Float, initialVelocity: Float = 0f) {
        settleJob?.cancel()
        settleJob = coroutineScope.launch {
            animate(
                initialValue = _progress,
                targetValue = target,
                initialVelocity = initialVelocity,
                animationSpec = animationSpec,
            ) { value, _ ->
                _progress = value
            }
        }
    }

    private companion object {
        const val PositionalThreshold = 0.35f
        const val FlingVelocityThreshold = 1.2f
    }
}

@Composable
fun rememberPlayerSheetState(
    initialValue: PlayerSheetValue = PlayerSheetValue.Collapsed,
): PlayerSheetState {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        PlayerSheetState(
            initialValue = initialValue,
            coroutineScope = scope,
        )
    }
}

/**
 * Готовый компонент плеера, объединяющий [CollapsedPlayer] и [ExpandedPlayer]
 * с бесшовной жеcтовой анимацией открытия/закрытия.
 */
@Composable
fun ExpandablePlayer(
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
    state: PlayerSheetState = rememberPlayerSheetState(),
    collapsedBottomPadding: Dp = mDimens.macro8, // Отступ снизу (например, над BottomBar)
    collapsedHorizontalPadding: Dp = mDimens.micro8,
) {
    ExpandablePlayerContainer(
        state = state,
        collapsedBottomPadding = collapsedBottomPadding,
        collapsedHorizontalPadding = collapsedHorizontalPadding,
        modifier = modifier,
        collapsedContent = {
            CollapsedPlayer(
                currentTrack = track,
                isPlaying = status == PlaybackStatus.Playing,
                dispatchIntent = dispatchIntent,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        expandedContent = {
            ExpandedPlayer(
                track = track,
                status = status,
                durationFormatted = durationFormatted,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                isFavorite = isFavorite,
                progressProvider = progressProvider,
                currentTimeProvider = currentTimeProvider,
                dispatchIntent = dispatchIntent,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

/**
 * Универсальный контейнер морфинга между свернутым и развернутым UI плеера.
 */
@Composable
fun ExpandablePlayerContainer(
    state: PlayerSheetState,
    collapsedContent: @Composable () -> Unit,
    expandedContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    collapsedBottomPadding: Dp = mDimens.macro8,
    collapsedHorizontalPadding: Dp = mDimens.micro8,
    draggingCornerRadius: Dp = 28.dp,
    scrimColor: Color = Color.Black,
) {
    val collapsedBgColor = mColors.surfaceContainerHigh
    val expandedBgColor = mColors.surfaceContainerLow
    val clipPath = remember { Path() }

    val dragModifier = Modifier.draggable(
        state = state.draggableState,
        orientation = Orientation.Vertical,
        onDragStarted = { state.onDragStarted() },
        onDragStopped = { velocity -> state.onDragStopped(velocity) },
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Затемнение фона позади плеера (рисуется только в фазе Draw)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val currentProgress = state.progress
                    if (currentProgress > 0f) {
                        drawRect(
                            color = scrimColor,
                            alpha = (currentProgress * 0.55f).coerceIn(0f, 1f),
                        )
                    }
                }
        )

        Layout(
            contents = listOf(
                { Box(modifier = dragModifier) { collapsedContent() } },
                { Box(modifier = dragModifier) { expandedContent() } },
            ),
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val progress = state.progress
                    val maxWidth = size.width
                    val maxHeight = size.height

                    val horizontalPadPx = collapsedHorizontalPadding.toPx()
                    val bottomPadPx = collapsedBottomPadding.toPx()

                    // Высота свернутого плеера вычисляется из диапазона драга
                    val collapsedTop = state.dragRangePx
                    val collapsedBottom = (maxHeight - bottomPadPx).coerceAtLeast(collapsedTop)
                    val collapsedHeight = (collapsedBottom - collapsedTop).coerceAtLeast(1f)

                    // Верхняя грань идет 1-в-1 за пальцем
                    val currentTop = lerp(collapsedTop, 0f, progress)

                    // Нижняя грань сначала держится над навигацией, затем перекрывает экран
                    val bottomFraction = FastOutSlowInEasing.transform(
                        ((progress - 0.2f) / 0.45f).coerceIn(0f, 1f)
                    )
                    val currentBottom = lerp(collapsedBottom, maxHeight, bottomFraction)

                    // Боковые отступы плавно уходят в 0
                    val sideFraction = ((progress - 0.15f) / 0.4f).coerceIn(0f, 1f)
                    val currentHorizontalInset = lerp(horizontalPadPx, 0f, sideFraction)

                    // Радиус скругления: Капсула -> Карточка при свайпе -> 0dp на полном экране
                    val pillRadius = collapsedHeight / 2f
                    val cardRadius = draggingCornerRadius.toPx()
                    val currentRadius = when {
                        progress < 0.15f -> lerp(pillRadius, cardRadius, progress / 0.15f)
                        progress < 0.85f -> cardRadius
                        else -> lerp(cardRadius, 0f, (progress - 0.85f) / 0.15f)
                    }

                    val morphRect = RoundRect(
                        rect = Rect(
                            left = currentHorizontalInset,
                            top = currentTop,
                            right = maxWidth - currentHorizontalInset,
                            bottom = currentBottom,
                        ),
                        cornerRadius = CornerRadius(currentRadius, currentRadius),
                    )

                    clipPath.rewind()
                    clipPath.addRoundRect(morphRect)

                    clipPath(clipPath) {
                        drawRect(color = lerp(collapsedBgColor, expandedBgColor, progress))
                        this@drawWithContent.drawContent()
                    }
                },
        ) { (collapsedMeasurables, expandedMeasurables), constraints ->
            val maxWidth = constraints.maxWidth
            val maxHeight = constraints.maxHeight

            val horizontalPadPx = collapsedHorizontalPadding.roundToPx()
            val bottomPadPx = collapsedBottomPadding.roundToPx()

            val collapsedWidth = (maxWidth - horizontalPadPx * 2).coerceAtLeast(0)
            val collapsedPlaceable = collapsedMeasurables.first().measure(
                Constraints.fixedWidth(collapsedWidth)
            )
            val expandedPlaceable = expandedMeasurables.first().measure(
                Constraints.fixed(maxWidth, maxHeight)
            )

            val collapsedHeight = collapsedPlaceable.height
            val collapsedTop = (maxHeight - bottomPadPx - collapsedHeight).coerceAtLeast(0)
            state.dragRangePx = collapsedTop.toFloat()

            layout(maxWidth, maxHeight) {
                val progress = state.progress
                val currentTop = lerp(collapsedTop.toFloat(), 0f, progress).roundToInt()

                // Collapsed быстро исчезает в начале движения (0% -> 25%)
                val collapsedAlpha = (1f - (progress / 0.25f)).coerceIn(0f, 1f)
                // Expanded плавно проявляется следом (8% -> 65%)
                val expandedAlpha = ((progress - 0.08f) / 0.57f).coerceIn(0f, 1f)

                val sideFraction = ((progress - 0.15f) / 0.4f).coerceIn(0f, 1f)
                val collapsedX = lerp(horizontalPadPx.toFloat(), 0f, sideFraction).roundToInt()

                // Когда плеер полностью свернут (progress == 0f), уводим ExpandedPlayer
                // за нижнюю границу экрана, чтобы он не перехватывал клики по экрану
                val expandedY = if (progress <= 0.001f) maxHeight else currentTop

                expandedPlaceable.placeWithLayer(
                    x = 0,
                    y = expandedY,
                    zIndex = if (progress >= 0.25f) 1f else 0f,
                ) {
                    alpha = expandedAlpha
                }

                collapsedPlaceable.placeWithLayer(
                    x = collapsedX,
                    y = currentTop,
                    zIndex = if (progress < 0.25f) 1f else 0f,
                ) {
                    alpha = collapsedAlpha
                }
            }
        }
    }
}