package com.brbx.design_system.components.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf

val LocalCurrentUserUrn = compositionLocalOf<String?> { null }
val currentUserUrn @Composable @ReadOnlyComposable get() = LocalCurrentUserUrn.current