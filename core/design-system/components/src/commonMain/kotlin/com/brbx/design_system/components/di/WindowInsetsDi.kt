package com.brbx.design_system.components.di

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

val LocalScaffoldPadding = compositionLocalOf { PaddingValues(0.dp) }

val LocalScaffoldWindowInsets = compositionLocalOf { WindowInsets(0, 0, 0, 0) }

val currentScaffoldPadding @Composable @ReadOnlyComposable get() = LocalScaffoldPadding.current // TODO Maybe remove
val currentScaffoldWindowInsets @Composable @ReadOnlyComposable get() = LocalScaffoldWindowInsets.current