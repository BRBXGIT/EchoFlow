package com.brbx.design_system.components.di.composition_local

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf

val LocalCurrentPlayingTrackId = compositionLocalOf<Long?> { null }
val LocalCurrentPlayingTrackPaused = compositionLocalOf<Boolean?> { null }

val currentPlayingTrackId @Composable @ReadOnlyComposable get() = LocalCurrentPlayingTrackId.current
val currentPlayingTrackPaused @Composable @ReadOnlyComposable get() = LocalCurrentPlayingTrackPaused.current