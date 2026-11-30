package com.brbx.player.composable

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.domain.model.enums.PlaybackStatus
import com.brbx.feature_common.model.UiUser
import com.brbx.feature_common.utils.raw
import com.brbx.player.model.ControlsState
import com.brbx.player.model.LikeState
import com.brbx.player.model.PlayerIntent
import com.brbx.player.model.PlayerTrack
import com.brbx.player.model.UiComment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun rememberPlayerSheetState(
    initialValue: PlayerSheetValue = PlayerSheetValue.Collapsed,
): PlayerSheetState {
    val animationSpec = mMotion.slowSpatialSpec<Float>()
    return rememberCoroutineScope().rememberWith {
        PlayerSheetStateImpl(
            initialValue = initialValue,
            coroutineScope = this,
            animationSpec = animationSpec,
        )
    }
}

enum class PlayerSheetValue {
    Collapsed,
    Expanded,
}

@Stable
interface PlayerSheetState {
    var dragRangePx: Float
    var collapsedHeightPx: Int
    val progress: Float
    val isExpanded: Boolean
    val draggableState: DraggableState

    fun onDragStarted()
    fun onDragStopped(velocityPxPerSec: Float)
    fun expand()
    fun collapse()
    fun toggle()
}

@Stable
private class PlayerSheetStateImpl(
    initialValue: PlayerSheetValue = PlayerSheetValue.Collapsed,
    private val coroutineScope: CoroutineScope,
    private val animationSpec: AnimationSpec<Float>,
) : PlayerSheetState {
    private var _progress by mutableFloatStateOf(
        if (initialValue == PlayerSheetValue.Expanded) 1f else 0f
    )
    private var settleJob: Job? = null

    override var dragRangePx = 1f
    override var collapsedHeightPx by mutableIntStateOf(0)
    override val progress get() = _progress
    override val isExpanded by derivedStateOf { _progress > 0.5f }

    override val draggableState = DraggableState { deltaPx ->
        val range = dragRangePx.coerceAtLeast(1f)
        _progress = (_progress - deltaPx / range).coerceIn(0f, 1f)
    }

    override fun onDragStarted() {
        settleJob?.cancel()
    }

    override fun onDragStopped(velocityPxPerSec: Float) {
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

    override fun expand() = animateTo(1f)

    override fun collapse() = animateTo(0f)

    override fun toggle() = if (isExpanded) collapse() else expand()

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
        const val PositionalThreshold = 0.39f
        const val FlingVelocityThreshold = 1.2f
    }
}

@Composable
internal fun ExpandablePlayer(
    activeCommentProvider: () -> UiComment?,
    trackProvider: () -> PlayerTrack,
    controlsProvider: () -> ControlsState,
    durationFormattedProvider: () -> String,
    progressProvider: () -> Float,
    currentTimeProvider: () -> String,
    dispatchIntent: (PlayerIntent) -> Unit,
    collapsedBottomOffsetPx: () -> Int,
    modifier: Modifier = Modifier,
    state: PlayerSheetState = rememberPlayerSheetState(),
    collapsedHorizontalPadding: Dp = mDimens.micro8,
    collapsedBottomPadding: Dp = mDimens.micro8,
) =
    ExpandablePlayerContainer(
        state = state,
        collapsedHorizontalPadding = collapsedHorizontalPadding,
        collapsedBottomPadding = collapsedBottomPadding,
        collapsedBottomOffsetPx = collapsedBottomOffsetPx,
        modifier = modifier,
        collapsedContent = {
            CollapsedPlayer(
                trackProvider = trackProvider,
                dispatchIntent = dispatchIntent,
                onExpandClick = state::expand,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        expandedContent = {
            ExpandedPlayer(
                activeCommentProvider = activeCommentProvider,
                trackProvider = trackProvider,
                controlsProvider = controlsProvider,
                durationFormattedProvider = durationFormattedProvider,
                progressProvider = progressProvider,
                currentTimeProvider = currentTimeProvider,
                dispatchIntent = dispatchIntent,
                onCollapseClick = state::collapse,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )

@Composable
private fun ExpandablePlayerContainer(
    state: PlayerSheetState,
    collapsedContent: @Composable () -> Unit,
    expandedContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    collapsedHorizontalPadding: Dp = mDimens.micro8,
    collapsedBottomPadding: Dp = mDimens.micro8,
    collapsedBottomOffsetPx: () -> Int = { 0 },
    draggingCornerRadius: Dp = 28.dp,
    scrimColor: Color = Color.Black,
) {
    ExpandablePlayerBackHandler(state.isExpanded, state::collapse)

    DisposableEffect(state) {
        onDispose { state.collapsedHeightPx = 0 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ExpandablePlayerContent(
            state = state,
            collapsedHorizontalPadding = collapsedHorizontalPadding,
            collapsedBottomPadding = collapsedBottomPadding,
            collapsedBottomOffsetPx = collapsedBottomOffsetPx,
            draggingCornerRadius = draggingCornerRadius,
            scrimColor = scrimColor,
            collapsedContent = collapsedContent,
            expandedContent = expandedContent,
        )
    }
}

@Composable
internal expect fun ExpandablePlayerBackHandler(
    isExpanded: Boolean,
    onBack: () -> Unit,
)

@Composable
private fun ExpandablePlayerContent(
    state: PlayerSheetState,
    collapsedHorizontalPadding: Dp,
    collapsedBottomPadding: Dp,
    collapsedBottomOffsetPx: () -> Int,
    draggingCornerRadius: Dp,
    scrimColor: Color,
    collapsedContent: @Composable () -> Unit,
    expandedContent: @Composable () -> Unit,
) {
    PlayerBackdropScrim(
        progressProvider = { state.progress },
        scrimColor = scrimColor,
    )
    ExpandablePlayerSheetLayout(
        state = state,
        collapsedHorizontalPadding = collapsedHorizontalPadding,
        collapsedBottomPadding = collapsedBottomPadding,
        collapsedBottomOffsetPx = collapsedBottomOffsetPx,
        draggingCornerRadius = draggingCornerRadius,
        collapsedContent = collapsedContent,
        expandedContent = expandedContent,
    )
}

@Composable
private fun PlayerBackdropScrim(
    progressProvider: () -> Float,
    scrimColor: Color,
    modifier: Modifier = Modifier,
) =
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val currentProgress = progressProvider()
                if (currentProgress > 0f) {
                    drawRect(
                        color = scrimColor,
                        alpha = (currentProgress * 0.55f).coerceIn(0f, 1f),
                    )
                }
            },
    )

@Composable
private fun ExpandablePlayerSheetLayout(
    state: PlayerSheetState,
    collapsedHorizontalPadding: Dp,
    collapsedBottomPadding: Dp,
    collapsedBottomOffsetPx: () -> Int,
    draggingCornerRadius: Dp,
    collapsedContent: @Composable () -> Unit,
    expandedContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val collapsedBgColor = CollapsedContainerColor
    val expandedBgColor = ExpandedContainerColor
    val clipPath = remember { Path() }

    val dragModifier = Modifier.draggable(
        state = state.draggableState,
        orientation = Orientation.Vertical,
        onDragStarted = { state.onDragStarted() },
        onDragStopped = { velocity -> state.onDragStopped(velocity) },
    )

    Layout(
        contents = listOf(
            { Box(dragModifier) { collapsedContent() } },
            { Box(dragModifier) { expandedContent() } },
        ),
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                val progress = state.progress
                val maxWidth = size.width
                val maxHeight = size.height

                val horizontalPadPx = collapsedHorizontalPadding.toPx()
                val bottomPadPx = collapsedBottomPadding.toPx() + collapsedBottomOffsetPx()

                val collapsedTop = state.dragRangePx
                val collapsedBottom = (maxHeight - bottomPadPx).coerceAtLeast(collapsedTop)
                val collapsedHeight = (collapsedBottom - collapsedTop).coerceAtLeast(1f)

                val currentTop = lerp(collapsedTop, 0f, progress)

                val bottomFraction = FastOutSlowInEasing.transform(
                    ((progress - 0.2f) / 0.45f).coerceIn(0f, 1f)
                )
                val currentBottom = lerp(collapsedBottom, maxHeight, bottomFraction)

                val sideFraction = ((progress - 0.15f) / 0.4f).coerceIn(0f, 1f)
                val currentHorizontalInset = lerp(horizontalPadPx, 0f, sideFraction)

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
        val baseBottomPadPx = collapsedBottomPadding.roundToPx()

        val collapsedWidth = (maxWidth - horizontalPadPx * 2).coerceAtLeast(0)
        val collapsedPlaceable = collapsedMeasurables.first().measure(
            Constraints.fixedWidth(collapsedWidth)
        )
        val expandedPlaceable = expandedMeasurables.first().measure(
            Constraints.fixed(maxWidth, maxHeight)
        )

        val collapsedHeight = collapsedPlaceable.height
        state.collapsedHeightPx = collapsedHeight

        layout(maxWidth, maxHeight) {
            val totalBottomPadPx = baseBottomPadPx + collapsedBottomOffsetPx()
            val collapsedTop = (maxHeight - totalBottomPadPx - collapsedHeight).coerceAtLeast(0)
            state.dragRangePx = collapsedTop.toFloat()

            val progress = state.progress
            val currentTop = lerp(collapsedTop.toFloat(), 0f, progress).roundToInt()

            val collapsedAlpha = 1f - FastOutSlowInEasing.transform((progress / 0.4f).coerceIn(0f, 1f))
            val expandedAlpha = FastOutSlowInEasing.transform(((progress - 0.2f) / 0.6f).coerceIn(0f, 1f))

            val sideFraction = ((progress - 0.15f) / 0.4f).coerceIn(0f, 1f)
            val collapsedX = lerp(horizontalPadPx.toFloat(), 0f, sideFraction).roundToInt()

            val expandedY = if (progress <= 0.001f) maxHeight else currentTop
            val collapsedY = if (progress >= 0.4f) maxHeight else currentTop

            expandedPlaceable.placeWithLayer(
                x = 0,
                y = expandedY,
                zIndex = if (progress >= 0.25f) 1f else 0f,
            ) {
                alpha = expandedAlpha
            }

            collapsedPlaceable.placeWithLayer(
                x = collapsedX,
                y = collapsedY,
                zIndex = if (progress < 0.25f) 1f else 0f,
            ) {
                alpha = collapsedAlpha
            }
        }
    }
}

private val PreviewTrack = PlayerTrack(
    status = PlaybackStatus.Playing,
    urn = "soundcloud:tracks:1",
    poster = null,
    title = "143 ways to lose yourself",
    author = raw("usedcvnt"),
)

private val PreviewActiveComment = UiComment(
    urn = "soundcloud:comments:1",
    body = "This drop is unreal!",
    timestamp = "00:32",
    user = UiUser(
        urn = "soundcloud:users:1",
        name = "Alex Rivera",
        avatarUrl = null,
        permalink = "alex-rivera",
    ),
)

@Composable
@EchoFlowScreenPreview
private fun ExpandablePlayerCollapsedPreview() =
    ExpandablePlayer(
        state = rememberPlayerSheetState(initialValue = PlayerSheetValue.Collapsed),
        activeCommentProvider = { PreviewActiveComment },
        trackProvider = { PreviewTrack },
        controlsProvider = { ControlsState(likeState = LikeState.Liked) },
        durationFormattedProvider = { "02:44" },
        progressProvider = { 0.33f },
        currentTimeProvider = { "00:32" },
        dispatchIntent = {},
        collapsedBottomOffsetPx = { 0 },
    )

@Composable
@EchoFlowScreenPreview
private fun ExpandablePlayerExpandedPreview() =
    ExpandablePlayer(
        state = rememberPlayerSheetState(initialValue = PlayerSheetValue.Expanded),
        activeCommentProvider = { PreviewActiveComment },
        trackProvider = { PreviewTrack },
        controlsProvider = { ControlsState(likeState = LikeState.Liked) },
        durationFormattedProvider = { "02:44" },
        progressProvider = { 0.33f },
        currentTimeProvider = { "00:32" },
        dispatchIntent = {},
        collapsedBottomOffsetPx = { 0 },
    )