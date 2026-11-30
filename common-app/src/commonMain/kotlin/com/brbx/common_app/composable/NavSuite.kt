package com.brbx.common_app.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.debug.compose.EchoFlowScreenPreview
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.components.utils.rememberIsLargeScreen
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mTypography
import com.brbx.home.HomeRoute
import com.brbx.navigation.EchoFlowNavKey
import com.brbx.navigation.Navigator
import com.brbx.navigation.TopLevelNavKey
import com.brbx.player.composable.PlayerSheetState
import com.brbx.player.composable.rememberPlayerSheetState
import com.brbx.search.SearchRoute
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

private val NavigationItems = persistentListOf(HomeRoute, SearchRoute)

@Composable
internal fun NavSuite(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    playerState: PlayerSheetState = rememberPlayerSheetState(),
    player: @Composable (collapsedBottomOffsetPx: () -> Int) -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    val layoutType = rememberNavSuiteType()

    val isNavigationBar = layoutType == NavSuiteType.NavigationBar
    val isVisible = !isNavigationBar || navigator.currentDestination in NavigationItems

    val navSuiteState = rememberNavSuiteScaffoldState(
        initialValue = if (isVisible) NavSuiteScaffoldValue.Visible else NavSuiteScaffoldValue.Hidden,
        defaultAnimationSpec = mMotion.fastSpatialSpec(),
    )

    LaunchedEffect(isVisible) {
        if (isVisible) {
            navSuiteState.show()
        } else {
            navSuiteState.hide()
        }
    }

    NavSuiteScaffold(
        layoutType = layoutType,
        state = navSuiteState,
        playerProgressProvider = { playerState.progress },
        collapsedPlayerHeightPxProvider = { playerState.collapsedHeightPx },
        playerGap = mDimens.micro8,
        modifier = modifier,
        navigationSuite = {
            NavSuiteBarSelector(
                layoutType = layoutType,
                items = NavigationItems,
                selectedItem = navigator.currentTopLevelDestination,
                onItemClick = { navigator.navigate(it) },
            )
        },
        player = player,
        content = { content() },
    )
}

@Composable
private fun rememberNavSuiteType(): NavSuiteType {
    val isLarge = rememberIsLargeScreen()
    return remember(isLarge) { if (isLarge) NavSuiteType.NavigationRail else NavSuiteType.NavigationBar }
}

@Composable
private fun NavSuiteBarSelector(
    layoutType: NavSuiteType,
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = mColors.surfaceContainer
    when (layoutType) {
        NavSuiteType.NavigationRail -> {
            CenteredNavigationRail(
                items = items,
                selectedItem = selectedItem,
                onItemClick = onItemClick,
                containerColor = containerColor,
                modifier = modifier,
            )
        }
        NavSuiteType.NavigationBar -> {
            BottomNavigationBar(
                items = items,
                selectedItem = selectedItem,
                onItemClick = onItemClick,
                containerColor = containerColor,
                modifier = modifier,
            )
        }
    }
}

// =========================================================================
// NAVIGATION RAIL (Container + Content)
// =========================================================================

@Composable
private fun CenteredNavigationRail(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
    containerColor: Color,
    modifier: Modifier = Modifier,
) =
    CenteredNavigationRailContainer(
        containerColor = containerColor,
        modifier = modifier,
    ) {
        CenteredNavigationRailContent(
            items = items,
            selectedItem = selectedItem,
            onItemClick = onItemClick,
        )
    }

@Composable
private fun CenteredNavigationRailContainer(
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) =
    NavigationRail(
        modifier = modifier,
        containerColor = containerColor,
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            content = content,
        )
    }

@Composable
private fun CenteredNavigationRailContent(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
) {
    items.forEach { item ->
        val selected = item == selectedItem
        NavigationRailItem(
            selected = selected,
            onClick = { if (!selected) onItemClick(item) },
            icon = {
                EchoFlowIcon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                )
            },
            label = {
                Text(
                    text = stringResource(item.textRes),
                    style = mTypography.labelLarge,
                )
            },
        )
    }
}

// =========================================================================
// BOTTOM NAVIGATION BAR (Container + Content)
// =========================================================================

@Composable
private fun BottomNavigationBar(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
    containerColor: Color,
    modifier: Modifier = Modifier,
) =
    BottomNavigationBarContainer(
        containerColor = containerColor,
        modifier = modifier,
    ) {
        BottomNavigationBarContent(
            items = items,
            selectedItem = selectedItem,
            onItemClick = onItemClick,
        )
    }

@Composable
private fun BottomNavigationBarContainer(
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) =
    NavigationBar(
        modifier = modifier,
        containerColor = containerColor,
        content = content,
    )

@Composable
private fun RowScope.BottomNavigationBarContent(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
) {
    items.forEach { item ->
        val selected = item == selectedItem
        NavigationBarItem(
            selected = selected,
            onClick = { if (!selected) onItemClick(item) },
            icon = {
                EchoFlowIcon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                )
            },
            label = {
                Text(
                    text = stringResource(item.textRes),
                    style = mTypography.labelLarge,
                )
            },
        )
    }
}

private object PreviewNavigator : Navigator {
    override val currentTopLevelDestination: TopLevelNavKey = HomeRoute
    override val currentDestination: EchoFlowNavKey = HomeRoute
    override val currentBackstack: List<EchoFlowNavKey> = listOf(HomeRoute)

    override fun navigate(key: EchoFlowNavKey) = Unit
    override fun navigateBack() = Unit
    override fun removePrevious() = Unit
    override fun removeAllExceptCurrent() = Unit
}

@Composable
@EchoFlowPreview
private fun BottomNavigationBarPreview() =
    BottomNavigationBar(
        items = NavigationItems,
        selectedItem = HomeRoute,
        onItemClick = {},
        containerColor = mColors.surfaceContainer,
    )

@Composable
@EchoFlowPreview
private fun CenteredNavigationRailPreview() =
    CenteredNavigationRail(
        items = NavigationItems,
        selectedItem = HomeRoute,
        onItemClick = {},
        containerColor = mColors.surfaceContainer,
        modifier = Modifier.height(240.dp),
    )

@Composable
@EchoFlowScreenPreview
private fun NavSuitePreview() =
    NavSuite(
        navigator = PreviewNavigator,
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "NavSuite Content",
                color = mColors.onBackground,
                style = mTypography.bodyLarge,
            )
        }
    }