package com.brbx.design_system.components.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private const val SheetHeightFraction = 0.82f

@Composable
fun EchoFlowSheetAdaptiveContainer(
    modifier: Modifier = Modifier,
    fraction: Float = SheetHeightFraction,
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        modifier = modifier.fillMaxHeight(fraction),
        content = content,
    )
