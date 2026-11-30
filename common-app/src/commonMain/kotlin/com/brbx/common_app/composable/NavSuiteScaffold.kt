package com.brbx.common_app.composable

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.di.LocalScaffoldPadding
import com.brbx.design_system.components.di.LocalScaffoldWindowInsets
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mTypography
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
private class DynamicNavSuiteWindowInsets(
    private val systemBars: WindowInsets,
    private val layoutTypeProvider: () -> NavSuiteType,
    private val state: NavSuiteScaffoldState,
    private val collapsedPlayerHeightPxProvider: () -> Int,
    private val playerGap: Dp,
) : WindowInsets {

    private fun visibleRailWidthPx(): Int {
        if (layoutTypeProvider() != NavSuiteType.NavigationRail) return 0
        val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)
        return (state.navRailWidthPx * navVisibility).roundToInt()
    }

    override fun getLeft(density: Density, layoutDirection: LayoutDirection): Int {
        val sysLeft = systemBars.getLeft(density, layoutDirection)
        return if (layoutTypeProvider() == NavSuiteType.NavigationRail && layoutDirection == LayoutDirection.Ltr) {
            (sysLeft - visibleRailWidthPx()).coerceAtLeast(0)
        } else {
            sysLeft
        }
    }

    override fun getTop(density: Density): Int =
        systemBars.getTop(density)

    override fun getRight(density: Density, layoutDirection: LayoutDirection): Int {
        val sysRight = systemBars.getRight(density, layoutDirection)
        return if (layoutTypeProvider() == NavSuiteType.NavigationRail && layoutDirection == LayoutDirection.Rtl) {
            (sysRight - visibleRailWidthPx()).coerceAtLeast(0)
        } else {
            sysRight
        }
    }

    override fun getBottom(density: Density): Int {
        val sysBottom = systemBars.getBottom(density)
        val isRail = layoutTypeProvider() == NavSuiteType.NavigationRail

        val bottomBasePx = if (isRail) {
            sysBottom
        } else {
            val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)
            val navBarHeight = maxOf(sysBottom, state.navBarHeightPx)
            lerp(sysBottom, navBarHeight, navVisibility)
        }

        val collapsedPlayerHeightPx = collapsedPlayerHeightPxProvider()
        val gapPx = with(density) { playerGap.roundToPx() }
        val playerOccupiedHeightPx = if (collapsedPlayerHeightPx > 0) {
            collapsedPlayerHeightPx + gapPx
        } else {
            0
        }

        return bottomBasePx + playerOccupiedHeightPx
    }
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
    val systemBars = WindowInsets.systemBars
    val dynamicWindowInsets = remember(
        systemBars,
        layoutType,
        state,
        collapsedPlayerHeightPxProvider,
        playerGap,
    ) {
        DynamicNavSuiteWindowInsets(
            systemBars = systemBars,
            layoutTypeProvider = { layoutType },
            state = state,
            collapsedPlayerHeightPxProvider = collapsedPlayerHeightPxProvider,
            playerGap = playerGap,
        )
    }
    val dynamicPadding = dynamicWindowInsets.asPaddingValues()

    Box(modifier = modifier.fillMaxSize()) {
        NavSuiteScaffoldContent(
            layoutType = layoutType,
            state = state,
            systemBars = systemBars,
            playerProgressProvider = playerProgressProvider,
            syncNavBarWithPlayer = syncNavBarWithPlayer,
            navigationSuite = navigationSuite,
            player = player,
            content = {
                CompositionLocalProvider(
                    LocalScaffoldPadding provides dynamicPadding,
                    LocalScaffoldWindowInsets provides dynamicWindowInsets,
                ) {
                    content(dynamicPadding)
                }
            },
        )
    }
}

@Composable
private fun NavSuiteScaffoldContent(
    layoutType: NavSuiteType,
    state: NavSuiteScaffoldState,
    systemBars: WindowInsets,
    playerProgressProvider: () -> Float,
    syncNavBarWithPlayer: Boolean,
    navigationSuite: @Composable () -> Unit,
    player: @Composable (collapsedBottomOffsetPx: () -> Int) -> Unit,
    content: @Composable () -> Unit,
) {
    val isNavigationRail = layoutType == NavSuiteType.NavigationRail
    val density = LocalDensity.current

    val collapsedBottomOffsetPx = remember(state, isNavigationRail, systemBars, density) {
        {
            val sysBottom = systemBars.getBottom(density)
            if (isNavigationRail) {
                sysBottom
            } else {
                val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)
                val navBarHeight = maxOf(sysBottom, state.navBarHeightPx)
                lerp(sysBottom, navBarHeight, navVisibility)
            }
        }
    }

    Layout(
        contents = listOf(
            {
                Box(modifier = Modifier.fillMaxSize()) {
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

        val visibleRailWidth = if (isNavigationRail) {
            val width = navPlaceable?.width ?: 0
            state.navRailWidthPx = width
            state.navBarHeightPx = 0
            val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)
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
                    val navVisibility = state.visibilityProgress.coerceIn(0f, 1f)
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

@Composable
@EchoFlowScreenPreview
private fun NavSuiteScaffoldBarPreview() =
    NavSuiteScaffold(
        layoutType = NavSuiteType.NavigationBar,
        navigationSuite = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(mColors.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Navigation Bar",
                    color = mColors.onSurface,
                    style = mTypography.labelLarge,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Main Content",
                color = mColors.onBackground,
                style = mTypography.bodyLarge,
            )
        }
    }

@Composable
@EchoFlowScreenPreview
private fun NavSuiteScaffoldRailPreview() =
    NavSuiteScaffold(
        layoutType = NavSuiteType.NavigationRail,
        navigationSuite = {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(80.dp)
                    .background(mColors.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Rail",
                    color = mColors.onSurface,
                    style = mTypography.labelLarge,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Main Content",
                color = mColors.onBackground,
                style = mTypography.bodyLarge,
            )
        }
    }