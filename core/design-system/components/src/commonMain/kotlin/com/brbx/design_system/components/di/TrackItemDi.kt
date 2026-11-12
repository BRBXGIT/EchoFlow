package com.brbx.design_system.components.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf

val LocalCurrentPlayingTrackUrn = compositionLocalOf<String?> { null }
val LocalCurrentPlayingTrackPaused = compositionLocalOf<Boolean?> { null }

val currentPlayingTrackUrn @Composable @ReadOnlyComposable get() = LocalCurrentPlayingTrackUrn.current
val currentPlayingTrackPaused @Composable @ReadOnlyComposable get() = LocalCurrentPlayingTrackPaused.current