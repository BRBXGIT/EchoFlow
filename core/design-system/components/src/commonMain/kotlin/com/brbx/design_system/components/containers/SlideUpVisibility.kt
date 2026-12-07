package com.brbx.design_system.components.containers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brbx.design_system.theme.mMotion

@Composable
fun SlideUpVisibility(
    isVisible: () -> Boolean,
    modifier: Modifier = Modifier,
    content: @Composable() AnimatedVisibilityScope.() -> Unit
) =
    AnimatedVisibility(
        visible = isVisible(),
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec(),
        ) + fadeIn(animationSpec = mMotion.nonSpatialFastSpec()),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = mMotion.fastSpatialSpec(),
        ) + fadeOut(animationSpec = mMotion.nonSpatialExtraFastSpec()),
        modifier = modifier,
        content = content,
    )