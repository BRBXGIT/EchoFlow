package com.brbx.player.composable

import androidx.compose.runtime.Composable
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.List
import dev.chiksmedina.solar.broken.list.Playlist2

@Composable
internal actual fun TopBarActionGroupContent(
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit
) =
    SurfaceCircleIconButton(
        imageVector = BrokenSolar.List.Playlist2,
        onClick = onQueueClick,
    )