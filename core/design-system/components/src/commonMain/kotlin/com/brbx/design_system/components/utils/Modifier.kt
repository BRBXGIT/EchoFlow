package com.brbx.design_system.components.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.verticalEdgeFade(
    fadeColor: Color,
    topFadeHeight: Dp = 0.dp,
    bottomFadeHeight: Dp = 0.dp,
): Modifier =
    drawWithContent {
        drawContent()
        val height = size.height
        if (height <= 0f) return@drawWithContent

        val maxFadePx = height / 3f
        val transparent = fadeColor.copy(alpha = 0f)

        if (topFadeHeight > 0.dp) {
            val topFadePx = topFadeHeight.toPx().coerceAtMost(maxFadePx)
            drawRect(
                brush = Brush.verticalGradient(
                    0f to fadeColor,
                    1f to transparent,
                    startY = 0f,
                    endY = topFadePx,
                ),
                size = Size(width = size.width, height = topFadePx),
            )
        }

        if (bottomFadeHeight > 0.dp) {
            val bottomFadePx = bottomFadeHeight.toPx().coerceAtMost(maxFadePx)
            val bottomStartY = height - bottomFadePx
            drawRect(
                brush = Brush.verticalGradient(
                    0f to transparent,
                    1f to fadeColor,
                    startY = bottomStartY,
                    endY = height,
                ),
                topLeft = Offset(x = 0f, y = bottomStartY),
                size = Size(width = size.width, height = bottomFadePx),
            )
        }
    }
