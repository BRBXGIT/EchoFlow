package com.brbx.design_system.components.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun PaddingValues.plusVertical(
    top: Dp = 0.dp,
    bottom: Dp = 0.dp,
): PaddingValues =
    PaddingValues(
        top = calculateTopPadding() + top,
        bottom = calculateBottomPadding() + bottom,
    )

fun PaddingValues.plusVertical(
    vertical: Dp,
): PaddingValues = plusVertical(top = vertical, bottom = vertical)
