package com.brbx.design_system.components.di

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf


val LocalScaffoldWindowInsets = compositionLocalOf { WindowInsets(0, 0, 0, 0) }

val currentScaffoldWindowInsets @Composable @ReadOnlyComposable get() = LocalScaffoldWindowInsets.current