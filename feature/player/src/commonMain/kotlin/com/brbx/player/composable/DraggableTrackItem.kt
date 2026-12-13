package com.brbx.player.composable

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.components.EchoFlowIconButton
import com.brbx.design_system.components.components.TrackAccess
import com.brbx.design_system.components.components.TrackItem
import com.brbx.design_system.components.di.currentPlayingTrackIsPlaying
import com.brbx.design_system.components.di.currentPlayingTrackUrn
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.EssentionalUi
import dev.chiksmedina.solar.broken.essentionalui.Reorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val DraggedScale = 1.02f
private const val DefaultScale = 1f
private const val DraggedZIndex = 1f
private const val DefaultZIndex = 0f
private const val OverscrollSpeedFactor = 0.25f

private val DragHandleButtonSize: Dp
    @Composable @ReadOnlyComposable get() = mDimens.macro5

private val DragHandleIconSize: Dp
    @Composable @ReadOnlyComposable get() = mDimens.macro1

private val DraggedElevation: Dp
    @Composable @ReadOnlyComposable get() = mDimens.micro4

private val OverscrollThreshold: Dp
    @Composable @ReadOnlyComposable get() = mDimens.macro8

@Stable
internal interface TrackDragDropState {
    val draggingItemKey: String?

    fun offsetForKey(itemKey: String): Float
    fun onDragStart(itemKey: String)
    fun onDrag(deltaY: Float)
    fun onDragEnd()
}

@Stable
private class TrackDragDropStateImpl(
    private val lazyListState: LazyListState,
    private val scope: CoroutineScope,
    private val hapticFeedback: HapticFeedback,
    private val overscrollThresholdPx: Float,
    private val settleSpec: SpringSpec<Float>,
    private val onMoveState: State<(fromIndex: Int, toIndex: Int) -> Unit>,
    private val canDragOverState: State<(targetIndex: Int) -> Boolean>,
    private val onDragEndState: State<(() -> Unit)?>,
) : TrackDragDropState {
    override var draggingItemKey: String? by mutableStateOf(null)
        private set

    var overscrollDelta: Float by mutableFloatStateOf(0f)
        private set

    private var draggingItemInitialOffset: Int = 0
    private var draggedDistance: Float by mutableFloatStateOf(0f)

    private var previousDraggingItemKey: String? by mutableStateOf(null)
    private val previousDraggingItemOffset = Animatable(0f)

    override fun offsetForKey(itemKey: String): Float = when (itemKey) {
        draggingItemKey -> {
            val currentItem = lazyListState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.key == itemKey }
            if (currentItem != null) {
                (draggingItemInitialOffset + draggedDistance) - currentItem.offset
            } else {
                0f
            }
        }
        previousDraggingItemKey -> previousDraggingItemOffset.value
        else -> 0f
    }

    override fun onDragStart(itemKey: String) {
        val item = lazyListState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == itemKey }
            ?: return
        previousDraggingItemKey = null
        draggingItemKey = itemKey
        draggingItemInitialOffset = item.offset
        draggedDistance = 0f
        overscrollDelta = 0f
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    override fun onDrag(deltaY: Float) {
        val key = draggingItemKey ?: return
        draggedDistance += deltaY

        val layoutInfo = lazyListState.layoutInfo
        val draggingItem = layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == key }
            ?: return

        val startOffset = draggingItemInitialOffset + draggedDistance
        val endOffset = startOffset + draggingItem.size
        checkForSwap(
            key = key,
            draggingItemIndex = draggingItem.index,
            startOffset = startOffset,
            itemSize = draggingItem.size,
        )

        overscrollDelta = computeOverscroll(
            startOffset = startOffset,
            endOffset = endOffset,
            viewportStart = layoutInfo.viewportStartOffset,
            viewportEnd = layoutInfo.viewportEndOffset,
        )
    }

    override fun onDragEnd() {
        val key = draggingItemKey ?: return
        val remainingOffset = offsetForKey(key)

        draggingItemKey = null
        draggedDistance = 0f
        draggingItemInitialOffset = 0
        overscrollDelta = 0f

        if (remainingOffset != 0f) {
            previousDraggingItemKey = key
            scope.launch {
                previousDraggingItemOffset.snapTo(remainingOffset)
                previousDraggingItemOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = settleSpec,
                )
                if (previousDraggingItemKey == key) {
                    previousDraggingItemKey = null
                }
            }
        }

        onDragEndState.value?.invoke()
    }

    fun onOverscroll() {
        val key = draggingItemKey ?: return
        val draggingItem = lazyListState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == key }
            ?: return

        val startOffset = draggingItemInitialOffset + draggedDistance
        checkForSwap(
            key = key,
            draggingItemIndex = draggingItem.index,
            startOffset = startOffset,
            itemSize = draggingItem.size,
        )
    }

    private fun checkForSwap(
        key: String,
        draggingItemIndex: Int,
        startOffset: Float,
        itemSize: Int,
    ) {
        val middleOffset = (startOffset + itemSize * 0.5f).toInt()
        val targetItem = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.key != key &&
                canDragOverState.value(item.index) &&
                middleOffset in item.offset..(item.offset + item.size)
        } ?: return

        val firstVisibleIndex = lazyListState.firstVisibleItemIndex
        val firstVisibleOffset = lazyListState.firstVisibleItemScrollOffset
        onMoveState.value(draggingItemIndex, targetItem.index)
        if (draggingItemIndex == firstVisibleIndex || targetItem.index == firstVisibleIndex) {
            lazyListState.requestScrollToItem(firstVisibleIndex, firstVisibleOffset)
        }
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    private fun computeOverscroll(
        startOffset: Float,
        endOffset: Float,
        viewportStart: Int,
        viewportEnd: Int,
    ): Float {
        val bottomOverflow = endOffset - (viewportEnd - overscrollThresholdPx)
        if (bottomOverflow > 0f) {
            return bottomOverflow * OverscrollSpeedFactor
        }

        val topOverflow = (viewportStart + overscrollThresholdPx) - startOffset
        if (topOverflow > 0f) {
            return -topOverflow * OverscrollSpeedFactor
        }

        return 0f
    }
}

@Composable
internal fun rememberTrackDragDropState(
    lazyListState: LazyListState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    canDragOver: (targetIndex: Int) -> Boolean = { true },
    onDragEnd: (() -> Unit)? = null,
): TrackDragDropState {
    val scope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val overscrollThresholdPx = with(LocalDensity.current) { OverscrollThreshold.toPx() }
    val settleSpec = mMotion.settleGestureSpec<Float>()
    val onMoveState = rememberUpdatedState(onMove)
    val canDragOverState = rememberUpdatedState(canDragOver)
    val onDragEndState = rememberUpdatedState(onDragEnd)

    val state = remember(lazyListState, scope, hapticFeedback, overscrollThresholdPx, settleSpec) {
        TrackDragDropStateImpl(
            lazyListState = lazyListState,
            scope = scope,
            hapticFeedback = hapticFeedback,
            overscrollThresholdPx = overscrollThresholdPx,
            settleSpec = settleSpec,
            onMoveState = onMoveState,
            canDragOverState = canDragOverState,
            onDragEndState = onDragEndState,
        )
    }

    LaunchedEffect(state) {
        snapshotFlow { state.overscrollDelta }
            .collectLatest { delta ->
                if (delta == 0f) return@collectLatest
                var scrolled: Float
                do {
                    scrolled = lazyListState.scrollBy(delta)
                    if (scrolled != 0f) {
                        state.onOverscroll()
                    }
                } while (scrolled != 0f)
            }
    }

    return state
}

@Composable
internal fun LazyItemScope.DraggableTrackItem(
    trackItem: TrackItem,
    dragDropState: TrackDragDropState,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    itemKey: String = trackItem.urn,
    isPlaying: Boolean = trackItem.urn == currentPlayingTrackUrn,
    isPaused: Boolean? = if (isPlaying) currentPlayingTrackIsPlaying?.not() else null,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    outerCorner: Dp = mShapes.extraLargeRadius,
    innerCorner: Dp = mShapes.smallRadius,
    isDragEnabled: Boolean = true,
) {
    val isDragging by rememberDerivedStateOf(dragDropState, itemKey) {
        dragDropState.draggingItemKey == itemKey
    }

    DraggableTrackItemContent(
        trackItem = trackItem,
        itemKey = itemKey,
        dragDropState = dragDropState,
        isDragging = isDragging,
        onClick = onClick,
        isPlaying = isPlaying,
        isPaused = isPaused,
        isFirst = isFirst,
        isLast = isLast,
        outerCorner = outerCorner,
        innerCorner = innerCorner,
        isDragEnabled = isDragEnabled,
        modifier = if (isDragging) modifier else modifier.animateItem(),
    )
}

@Composable
private fun DraggableTrackItemContent(
    trackItem: TrackItem,
    itemKey: String,
    dragDropState: TrackDragDropState,
    isDragging: Boolean,
    onClick: (String) -> Unit,
    isPlaying: Boolean,
    isPaused: Boolean?,
    isFirst: Boolean,
    isLast: Boolean,
    outerCorner: Dp,
    innerCorner: Dp,
    isDragEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val scaleState = animateFloatAsState(
        targetValue = if (isDragging) DraggedScale else DefaultScale,
        animationSpec = mMotion.pressGestureSpec(),
        label = "draggable_track_scale",
    )

    val draggedElevationPx = with(LocalDensity.current) { DraggedElevation.toPx() }
    val elevationState = animateFloatAsState(
        targetValue = if (isDragging) draggedElevationPx else 0f,
        animationSpec = mMotion.pressGestureSpec(),
        label = "draggable_track_elevation",
    )

    val shadowShape = remember(isFirst, isLast, outerCorner, innerCorner) {
        RoundedCornerShape(
            topStart = if (isFirst) outerCorner else innerCorner,
            topEnd = if (isFirst) outerCorner else innerCorner,
            bottomEnd = if (isLast) outerCorner else innerCorner,
            bottomStart = if (isLast) outerCorner else innerCorner,
        )
    }

    TrackItem(
        trackItem = trackItem,
        onClick = onClick,
        isPlaying = isPlaying,
        isPaused = isPaused,
        isFirst = isFirst,
        isLast = isLast,
        outerCorner = outerCorner,
        innerCorner = innerCorner,
        leadingContent = if (isDragEnabled) {
            {
                DragHandleButton(
                    itemKey = itemKey,
                    isPlaying = isPlaying,
                    dragDropState = dragDropState,
                )
            }
        } else {
            null
        },
        modifier = modifier
            .zIndex(if (isDragging) DraggedZIndex else DefaultZIndex)
            .graphicsLayer {
                translationY = dragDropState.offsetForKey(itemKey)
                scaleX = scaleState.value
                scaleY = scaleState.value
                shadowElevation = elevationState.value
                shape = shadowShape
            },
    )
}

@Composable
private fun DragHandleButton(
    itemKey: String,
    isPlaying: Boolean,
    dragDropState: TrackDragDropState,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (isPlaying) mColors.onPrimaryContainer else mColors.onSurfaceVariant

    EchoFlowIconButton(
        imageVector = BrokenSolar.EssentionalUi.Reorder,
        iconSize = DragHandleIconSize,
        colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
        onClick = {},
        modifier = modifier
            .size(DragHandleButtonSize)
            .pointerInput(dragDropState, itemKey) {
                detectVerticalDragGestures(
                    onDragStart = { dragDropState.onDragStart(itemKey) },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragDropState.onDrag(dragAmount)
                    },
                    onDragEnd = dragDropState::onDragEnd,
                    onDragCancel = dragDropState::onDragEnd,
                )
            },
    )
}

@Composable
@EchoFlowPreview
private fun DraggableTrackItemPreview() {
    var tracks by remember {
        mutableStateOf(
            listOf(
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
                    title = "143 ways to lose yourself",
                    poster = null,
                    artist = "usedcvnt",
                    access = TrackAccess.Playable,
                ),
                TrackItem(
                    urn = "soundcloud:tracks:4",
                    title = "Resonance",
                    poster = null,
                    artist = "HOME",
                    access = TrackAccess.Playable,
                ),
            ),
        )
    }

    val lazyListState = rememberLazyListState()
    val dragDropState = rememberTrackDragDropState(
        lazyListState = lazyListState,
        onMove = { fromIndex, toIndex ->
            tracks = tracks.toMutableList().apply {
                add(toIndex, removeAt(fromIndex))
            }
        },
    )

    LazyColumn(
        state = lazyListState,
        contentPadding = PaddingValues(all = mDimens.micro4),
        verticalArrangement = Arrangement.spacedBy(space = mDimens.micro2),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(
            items = tracks,
            key = { _, (urn) -> urn },
        ) { index, track ->
            DraggableTrackItem(
                trackItem = track,
                dragDropState = dragDropState,
                onClick = {},
                isPlaying = index == 0,
                isPaused = false,
                isFirst = index == 0,
                isLast = index == tracks.lastIndex,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
