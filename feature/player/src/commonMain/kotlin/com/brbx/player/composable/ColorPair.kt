package com.brbx.player.composable

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
internal data class ColorPair(
    val container: Color,
    val content: Color,
)