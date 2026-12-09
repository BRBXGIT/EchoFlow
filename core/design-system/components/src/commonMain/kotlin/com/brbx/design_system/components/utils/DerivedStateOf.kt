package com.brbx.design_system.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember

@Composable
inline fun <T> rememberDerivedStateOf(
    crossinline calculation: () -> T,
): State<T> = remember { derivedStateOf { calculation() } }

@Composable
inline fun <T> rememberDerivedStateOf(
    key1: Any?,
    crossinline calculation: () -> T,
): State<T> = remember(key1) { derivedStateOf { calculation() } }

@Composable
inline fun <T> rememberDerivedStateOf(
    key1: Any?,
    key2: Any?,
    crossinline calculation: () -> T,
): State<T> = remember(key1, key2) { derivedStateOf { calculation() } }

@Composable
inline fun <T> rememberDerivedStateOf(
    key1: Any?,
    key2: Any?,
    key3: Any?,
    crossinline calculation: () -> T,
): State<T> = remember(key1, key2, key3) { derivedStateOf { calculation() } }

@Composable
inline fun <T> rememberDerivedStateOf(
    vararg keys: Any?,
    crossinline calculation: () -> T,
): State<T> = remember(keys = keys) { derivedStateOf { calculation() } }
