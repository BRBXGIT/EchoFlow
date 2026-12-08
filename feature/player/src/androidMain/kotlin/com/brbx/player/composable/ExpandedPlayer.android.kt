package com.brbx.player.composable

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mShapes
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.broken.ElectronicDevices
import dev.chiksmedina.solar.broken.List
import dev.chiksmedina.solar.broken.electronicdevices.HeadphonesRoundSound
import dev.chiksmedina.solar.broken.list.Playlist2

@Composable
internal actual fun TopBarActionGroupContent(
    onOutputDeviceClick: () -> Unit,
    onQueueClick: () -> Unit
) {
    val smallRadius = mShapes.smallRadius
    val leftPillShape = RoundedCornerShape(
        topStart = CornerSize(50),
        bottomStart = CornerSize(50),
        topEnd = CornerSize(smallRadius),
        bottomEnd = CornerSize(smallRadius),
    )
    val rightPillShape = RoundedCornerShape(
        topStart = CornerSize(smallRadius),
        bottomStart = CornerSize(smallRadius),
        topEnd = CornerSize(50),
        bottomEnd = CornerSize(50),
    )

    SegmentedIconButton(
        imageVector = BrokenSolar.ElectronicDevices.HeadphonesRoundSound,
        shape = leftPillShape,
        onClick = onOutputDeviceClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
    SegmentedIconButton(
        imageVector = BrokenSolar.List.Playlist2,
        shape = rightPillShape,
        onClick = onQueueClick,
        modifier = Modifier.size(width = mDimens.macro8, height = mDimens.macro7),
    )
}