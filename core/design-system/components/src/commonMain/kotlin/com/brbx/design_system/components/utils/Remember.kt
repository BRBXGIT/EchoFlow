package com.brbx.design_system.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisallowComposableCalls
import androidx.compose.runtime.remember

@Composable
inline fun <T, R> T.rememberWith(
    crossinline calculation: @DisallowComposableCalls T.() -> R,
): R = remember(this) { calculation() }

@Composable
inline fun <T, R> T.rememberWith(
    key1: Any?,
    crossinline calculation: @DisallowComposableCalls T.() -> R,
): R = remember(this, key1) { calculation() }

@Composable
inline fun <T, R> T.rememberWith(
    key1: Any?,
    key2: Any?,
    crossinline calculation: @DisallowComposableCalls T.() -> R,
): R = remember(this, key1, key2) { calculation() }

@Composable
inline fun <T, R> T.rememberWith(
    vararg keys: Any?,
    crossinline calculation: @DisallowComposableCalls T.() -> R,
): R = remember(this, *keys) { calculation() }