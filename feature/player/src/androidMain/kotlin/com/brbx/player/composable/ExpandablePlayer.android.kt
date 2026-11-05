package com.brbx.player.composable

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
internal actual fun ExpandablePlayerBackHandler(
    isExpanded: Boolean,
    onBack: () -> Unit,
) =
    BackHandler {
        if (isExpanded) onBack()
    }