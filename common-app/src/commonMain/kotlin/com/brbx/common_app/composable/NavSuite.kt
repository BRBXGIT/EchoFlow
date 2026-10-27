package com.brbx.common_app.composable

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuite
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.brbx.design_system.components.components.EchoFlowIcon
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mTypography
import com.brbx.home.HomeRoute
import com.brbx.navigation.Navigator
import com.brbx.navigation.TopLevelNavKey
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

private val NavigationItems = persistentListOf(HomeRoute)

@Composable
internal fun NavSuite(
    navigator: Navigator,
    content: @Composable () -> Unit = {},
) {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val railContainerColor = mColors.surfaceContainer

    val layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    NavigationSuiteScaffoldLayout(
        navigationSuite = {
            when (layoutType) {
                NavigationSuiteType.NavigationRail -> {
                    CenteredNavigationRail(
                        items = NavigationItems,
                        selectedItem = navigator.currentTopLevelDestination,
                        onItemClick = { navigator.navigate(it) },
                        containerColor = railContainerColor
                    )
                }
                else -> {
                    val isVisible = navigator.currentDestination in NavigationItems
                    val bottomBarOffsetY = animateDpAsState(
                        targetValue = if (isVisible) 0.dp else 80.dp,
                        animationSpec = mMotion.fastSpatialSpec(),
                    )
                    DefaultNavigationSuite(
                        modifier = Modifier.offset { IntOffset(x = 0, y = bottomBarOffsetY.value.roundToPx()) },
                        items = NavigationItems,
                        selectedItem = navigator.currentTopLevelDestination,
                        onItemClick = { navigator.navigate(it) },
                        layoutType = layoutType,
                        colors = NavigationSuiteDefaults.colors(navigationRailContainerColor = railContainerColor)
                    )
                }
            }
        },
        content = content
    )
}

@Composable
private fun CenteredNavigationRail(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
    containerColor: Color,
    modifier: Modifier = Modifier,
) =
    NavigationRail(
        modifier = modifier,
        containerColor = containerColor,
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            items.forEach { item ->
                val selected = item == selectedItem
                NavigationRailItem(
                    selected = selected,
                    onClick = { if (!selected) onItemClick(item) },
                    icon = {
                        EchoFlowIcon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(item.textRes),
                            style = mTypography.labelLarge
                        )
                    }
                )
            }
        }
    }

@Composable
private fun DefaultNavigationSuite(
    items: ImmutableList<TopLevelNavKey>,
    selectedItem: TopLevelNavKey?,
    onItemClick: (TopLevelNavKey) -> Unit,
    layoutType: NavigationSuiteType,
    colors: androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteColors,
    modifier: Modifier = Modifier,
) {
    val suiteItems: NavigationSuiteScope.() -> Unit = remember(items, selectedItem, onItemClick) {
        {
            items.forEach { item ->
                val selected = item == selectedItem
                item(
                    selected = selected,
                    onClick = { if (!selected) onItemClick(item) },
                    icon = {
                        EchoFlowIcon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(item.textRes),
                            style = mTypography.labelLarge
                        )
                    }
                )
            }
        }
    }

    NavigationSuite(
        modifier = modifier,
        layoutType = layoutType,
        colors = colors,
        content = suiteItems
    )
}