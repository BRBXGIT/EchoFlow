package com.brbx.common_app.composable

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.brbx.design_system.components.di.LocalScaffoldPadding
import com.brbx.design_system.components.di.LocalScaffoldWindowInsets
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal enum class NavSuiteType {
    NavigationBar,
    NavigationRail,
}

internal enum class NavSuiteScaffoldValue {
    Visible,
    Hidden,
}

@Stable
internal interface NavSuiteScaffoldState {
    val currentValue: NavSuiteScaffoldValue
    val targetValue: NavSuiteScaffoldValue
    val visibilityProgress: Float
    val isVisible: Boolean

    var navBarHeightPx: Int
    var navRailWidthPx: Int

    suspend fun show(animationSpec: AnimationSpec<Float>? = null)
    suspend fun hide(animationSpec: AnimationSpec<Float>? = null)
    suspend fun animateTo(
        target: NavSuiteScaffoldValue,
        animationSpec: AnimationSpec<Float>? = null,
    )
    suspend fun snapTo(target: NavSuiteScaffoldValue)

    fun setVisibleAsync(
        visible: Boolean,
        animationSpec: AnimationSpec<Float>? = null,
    )
}

@Composable
internal fun rememberNavSuiteScaffoldState(
    initialValue: NavSuiteScaffoldValue = NavSuiteScaffoldValue.Visible,
    defaultAnimationSpec: AnimationSpec<Float> = mMotion.fastSpatialSpec(),
): NavSuiteScaffoldState {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        NavSuiteScaffoldStateImpl(
            initialValue = initialValue,
            coroutineScope = scope,
            defaultAnimationSpec = defaultAnimationSpec,
        )
    }
}

@Stable
private class NavSuiteScaffoldStateImpl(
    initialValue: NavSuiteScaffoldValue,
    private val coroutineScope: CoroutineScope,
    private val defaultAnimationSpec: AnimationSpec<Float>,
) : NavSuiteScaffoldState {

    private var _visibilityProgress by mutableFloatStateOf(
        if (initialValue == NavSuiteScaffoldValue.Visible) 1f else 0f
    )
    private var _targetValue: NavSuiteScaffoldValue = initialValue
    private var animationJob: Job? = null

    override var navBarHeightPx by mutableIntStateOf(0)
    override var navRailWidthPx by mutableIntStateOf(0)

    override val visibilityProgress: Float
        get() = _visibilityProgress

    override val isVisible: Boolean
        get() = _visibilityProgress > 0.5f

    override val currentValue: NavSuiteScaffoldValue
        get() = if (isVisible) NavSuiteScaffoldValue.Visible else NavSuiteScaffoldValue.Hidden

    override val targetValue: NavSuiteScaffoldValue
        get() = _targetValue

    override suspend fun show(animationSpec: AnimationSpec<Float>?) =
        animateTo(NavSuiteScaffoldValue.Visible, animationSpec)

    override suspend fun hide(animationSpec: AnimationSpec<Float>?) =
        animateTo(NavSuiteScaffoldValue.Hidden, animationSpec)

    override suspend fun animateTo(
        target: NavSuiteScaffoldValue,
        animationSpec: AnimationSpec<Float>?,
    ) {
        animationJob?.cancel()
        _targetValue = target
        val targetProgress = if (target == NavSuiteScaffoldValue.Visible) 1f else 0f
        if (_visibilityProgress == targetProgress) return

        animate(
            initialValue = _visibilityProgress,
            targetValue = targetProgress,
            animationSpec = animationSpec ?: defaultAnimationSpec,
        ) { value, _ ->
            _visibilityProgress = value
        }
    }

    override suspend fun snapTo(target: NavSuiteScaffoldValue) {
        animationJob?.cancel()
        _targetValue = target
        _visibilityProgress = if (target == NavSuiteScaffoldValue.Visible) 1f else 0f
    }

    override fun setVisibleAsync(
        visible: Boolean,
        animationSpec: AnimationSpec<Float>?,
    ) {
        animationJob?.cancel()
        val target = if (visible) NavSuiteScaffoldValue.Visible else NavSuiteScaffoldValue.Hidden
        _targetValue = target
        val targetProgress = if (visible) 1f else 0f
        animationJob = coroutineScope.launch {
            animate(
                initialValue = _visibilityProgress,
                targetValue = targetProgress,
                animationSpec = animationSpec ?: defaultAnimationSpec,
            ) { value, _ ->
                _visibilityProgress = value
            }
        }
    }
}

@Stable
private class DynamicNavSuitePaddingValues(
    private val densityProvider: () -> Density,
) : PaddingValues {
    var leftPx by mutableIntStateOf(0)
    var topPx by mutableIntStateOf(0)
    var rightPx by mutableIntStateOf(0)
    var bottomPx by mutableIntStateOf(0)

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        with(densityProvider()) { leftPx.toDp() }

    override fun calculateTopPadding(): Dp =
        with(densityProvider()) { topPx.toDp() }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        with(densityProvider()) { rightPx.toDp() }

    override fun calculateBottomPadding(): Dp =
        with(densityProvider()) { bottomPx.toDp() }
}

@Stable
private class DynamicNavSuiteWindowInsets(
    private val systemBars: WindowInsets,
    private val dynamicPadding: DynamicNavSuitePaddingValues,
) : WindowInsets {
    override fun getLeft(density: Density, layoutDirection: LayoutDirection): Int =
        maxOf(systemBars.getLeft(density, layoutDirection), dynamicPadding.leftPx)

    override fun getTop(density: Density): Int =
        maxOf(systemBars.getTop(density), dynamicPadding.topPx)

    override fun getRight(density: Density, layoutDirection: LayoutDirection): Int =
        maxOf(systemBars.getRight(density, layoutDirection), dynamicPadding.rightPx)

    override fun getBottom(density: Density): Int =
        maxOf(systemBars.getBottom(density), dynamicPadding.bottomPx)
}

@Composable
internal fun NavSuiteScaffold(
    layoutType: NavSuiteType,
    navigationSuite: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    state: NavSuiteScaffoldState = rememberNavSuiteScaffoldState(),
    playerProgressProvider: () -> Float = { 0f },
    collapsedPlayerHeightPxProvider: () -> Int = { 0 },
    syncNavBarWithPlayer: Boolean = true,
    playerGap: Dp = mDimens.micro8,
    player: @Composable (collapsedBottomOffsetPx: () -> Int) -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val systemBars = WindowInsets.systemBars
    val dynamicPadding = remember { DynamicNavSuitePaddingValues { density } }
    val dynamicWindowInsets = remember(systemBars, dynamicPadding) {
        DynamicNavSuiteWindowInsets(
            systemBars = systemBars,
            dynamicPadding = dynamicPadding,
        )
    }

    NavSuiteScaffoldContainer(
        paddingValues = dynamicPadding,
        windowInsets = dynamicWindowInsets,
        modifier = modifier,
    ) {
        NavSuiteScaffoldContent(
            layoutType = layoutType,
            state = state,
            paddingState = dynamicPadding,
            playerProgressProvider = playerProgressProvider,
            collapsedPlayerHeightPxProvider = collapsedPlayerHeightPxProvider,
            syncNavBarWithPlayer = syncNavBarWithPlayer,
            playerGap = playerGap,
            navigationSuite = navigationSuite,
            player = player,
            content = { content(dynamicPadding) },
        )
    }
}

@Composable
private fun NavSuiteScaffoldContainer(
    paddingValues: PaddingValues,
    windowInsets: WindowInsets,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) =
    CompositionLocalProvider(
        LocalScaffoldPadding provides paddingValues,
        LocalScaffoldWindowInsets provides windowInsets,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            content()
        }
    }

@Composable
private fun NavSuiteScaffoldContent(
    layoutType: NavSuiteType,
    state: NavSuiteScaffoldState,
    paddingState: DynamicNavSuitePaddingValues,
    playerProgressProvider: () -> Float,
    collapsedPlayerHeightPxProvider: () -> Int,
    syncNavBarWithPlayer: Boolean,
    playerGap: Dp,
    navigationSuite: @Composable () -> Unit,
    player: @Composable (collapsedBottomOffsetPx: () -> Int) -> Unit,
    content: @Composable () -> Unit,
) {
    val isNavigationRail = layoutType == NavSuiteType.NavigationRail

    val consumedSystemInsets = if (isNavigationRail) {
        WindowInsets.systemBars.only(WindowInsetsSides.Start)
    } else {
        WindowInsets.systemBars.only(WindowInsetsSides.Bottom)
    }

    val collapsedBottomOffsetPx = remember(state, isNavigationRail) {
        {
            if (isNavigationRail) {
                0
            } else {
                (state.navBarHeightPx * state.visibilityProgress).roundToInt()
            }
        }
    }

    Layout(
        contents = listOf(
            {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .consumeWindowInsets(consumedSystemInsets),
                ) {
                    content()
                }
            },
            { navigationSuite() },
            { player(collapsedBottomOffsetPx) },
        ),
        modifier = Modifier.fillMaxSize(),
    ) { (contentMeasurables, navMeasurables, playerMeasurables), constraints ->
        val maxWidth = constraints.maxWidth
        val maxHeight = constraints.maxHeight
        val gapPx = playerGap.roundToPx()

        val navPlaceable = if (isNavigationRail) {
            navMeasurables.firstOrNull()?.measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = maxWidth,
                    minHeight = maxHeight,
                    maxHeight = maxHeight,
                )
            )
        } else {
            navMeasurables.firstOrNull()?.measure(
                Constraints(
                    minWidth = maxWidth,
                    maxWidth = maxWidth,
                    minHeight = 0,
                    maxHeight = maxHeight,
                )
            )
        }

        val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)

        val visibleRailWidth = if (isNavigationRail) {
            val width = navPlaceable?.width ?: 0
            state.navRailWidthPx = width
            state.navBarHeightPx = 0
            (width * navVisibility).roundToInt()
        } else {
            val height = navPlaceable?.height ?: 0
            state.navBarHeightPx = height
            state.navRailWidthPx = 0
            0
        }

        val workAreaWidth = (maxWidth - visibleRailWidth).coerceAtLeast(0)
        val workAreaConstraints = Constraints.fixed(workAreaWidth, maxHeight)

        val playerPlaceable = playerMeasurables.firstOrNull()?.measure(workAreaConstraints)

        val visibleNavBarHeightPx = if (isNavigationRail) {
            0
        } else {
            ((navPlaceable?.height ?: 0) * navVisibility).roundToInt()
        }
        val collapsedPlayerHeightPx = collapsedPlayerHeightPxProvider()
        val playerOccupiedHeightPx = if (collapsedPlayerHeightPx > 0) {
            collapsedPlayerHeightPx + gapPx * 2
        } else {
            0
        }
        paddingState.bottomPx = visibleNavBarHeightPx + playerOccupiedHeightPx

        val contentPlaceable = contentMeasurables.first().measure(workAreaConstraints)

        layout(maxWidth, maxHeight) {
            if (isNavigationRail) {
                contentPlaceable.placeRelative(
                    x = visibleRailWidth,
                    y = 0,
                    zIndex = 0f,
                )

                playerPlaceable?.placeRelative(
                    x = visibleRailWidth,
                    y = 0,
                    zIndex = 1f,
                )

                navPlaceable?.let { rail ->
                    val railX = visibleRailWidth - rail.width
                    rail.placeRelative(
                        x = railX,
                        y = 0,
                        zIndex = 2f,
                    )
                }
            } else {
                contentPlaceable.placeRelative(
                    x = 0,
                    y = 0,
                    zIndex = 0f,
                )

                navPlaceable?.let { bar ->
                    val playerProgress = if (syncNavBarWithPlayer) {
                        playerProgressProvider().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val effectiveVisibility = (navVisibility * (1f - playerProgress)).coerceIn(0f, 1f)
                    val offsetY = (bar.height * (1f - effectiveVisibility)).roundToInt()
                    bar.placeRelative(
                        x = 0,
                        y = maxHeight - bar.height + offsetY,
                        zIndex = 1f,
                    )
                }

                playerPlaceable?.placeRelative(
                    x = 0,
                    y = 0,
                    zIndex = 2f,
                )
            }
        }
    }
}