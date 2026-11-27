package com.brbx.design_system.components.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.utils.rememberDerivedStateOf
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EchoFlowSheet(
    isVisible: () -> Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isVisible()) {
        val radius = mShapes.mediumRadius
        val sheetShape = remember(radius) {
            RoundedCornerShape(
                topStart = radius,
                topEnd = radius,
            )
        }

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            content = content,
            contentWindowInsets = {
                WindowInsets.navigationBars.only(
                    sides = WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                )
            },
            dragHandle = {
                EchoFlowSheetDragHandle(scrollBehavior = scrollBehavior)
            },
            shape = sheetShape,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EchoFlowSheetDragHandle(
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    unscrolledColor: Color = mColors.surfaceContainer.copy(alpha = 0f),
    scrolledColor: Color = mColors.surfaceContainer,
) {
    val isScrolled by rememberDerivedStateOf(scrollBehavior) {
        scrollBehavior != null &&
            scrollBehavior.state.contentOffset < -0.01f
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (isScrolled) scrolledColor else unscrolledColor,
        animationSpec = mMotion.nonSpatialFastSpec(),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .drawBehind { drawRect(backgroundColor) }
            .windowInsetsPadding(insets = WindowInsets.statusBars.only(sides = WindowInsetsSides.Top)),
    ) {
        BottomSheetDefaults.DragHandle()
    }
}

@Composable
@EchoFlowPreview
private fun EchoFlowSheetDragHandlePreview() =
    EchoFlowSheetDragHandle()

