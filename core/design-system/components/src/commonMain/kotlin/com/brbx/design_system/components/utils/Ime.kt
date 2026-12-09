package com.brbx.design_system.components.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun ClearFocusOnImeHideEffect() {
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val imeInsets = WindowInsets.ime

    LaunchedEffect(imeInsets, density) {
        var wasImeVisible = false
        snapshotFlow { imeInsets.getBottom(density) > 0 }
            .distinctUntilChanged()
            .collect { isImeVisible ->
                if (wasImeVisible && !isImeVisible) {
                    focusManager.clearFocus()
                }
                wasImeVisible = isImeVisible
            }
    }
}
