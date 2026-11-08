package com.brbx.design_system.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer

fun Color.asColorProducer(): ColorProducer = ColorProducer { this }

fun State<Color>.asColorProducer(): ColorProducer = ColorProducer { value }

fun ColorProducer.withAlpha(alpha: Float): ColorProducer =
    ColorProducer { invoke().copy(alpha = alpha) }

fun ColorProducer.withAlpha(alphaProducer: () -> Float): ColorProducer =
    ColorProducer { invoke().copy(alpha = alphaProducer()) }

@Composable
fun ColorProducer.rememberWithAlpha(alpha: Float): ColorProducer =
    remember(this, alpha) { withAlpha(alpha) }

@Composable
fun rememberColorProducer(color: Color): ColorProducer =
    remember(color) { color.asColorProducer() }

@Composable
inline fun rememberColorProducer(
    key1: Any?,
    crossinline calculation: () -> Color,
): ColorProducer = remember(key1) { ColorProducer { calculation() } }

@Composable
inline fun rememberColorProducer(
    key1: Any?,
    key2: Any?,
    crossinline calculation: () -> Color,
): ColorProducer = remember(key1, key2) { ColorProducer { calculation() } }

@Composable
inline fun rememberColorProducer(
    vararg keys: Any?,
    crossinline calculation: () -> Color,
): ColorProducer = remember(keys = keys) { ColorProducer { calculation() } }
