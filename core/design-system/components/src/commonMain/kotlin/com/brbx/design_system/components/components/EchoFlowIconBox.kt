package com.brbx.design_system.components.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.utils.ColorPair
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mShapes
import dev.chiksmedina.solar.BoldSolar
import dev.chiksmedina.solar.BrokenSolar
import dev.chiksmedina.solar.bold.VideoAudioSound
import dev.chiksmedina.solar.bold.videoaudiosound.Play
import dev.chiksmedina.solar.broken.ElectronicDevices
import dev.chiksmedina.solar.broken.electronicdevices.TurntableMusicNote

@Composable
fun EchoFlowIconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = mColors.primaryContainer,
    contentColor: Color = mColors.onPrimaryContainer,
    shape: Shape = CircleShape,
    iconSize: Dp = mDimens.macro3,
) =
    EchoFlowIconBox(
        icon = icon,
        shape = { shape },
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        iconSize = iconSize,
    )

@Composable
fun EchoFlowIconBox(
    icon: ImageVector,
    shape: () -> Shape,
    modifier: Modifier = Modifier,
    containerColor: Color = mColors.primaryContainer,
    contentColor: Color = mColors.onPrimaryContainer,
    iconSize: Dp = mDimens.macro3,
) =
    Box(
        modifier = modifier.drawWithCache {
            val currentShape = shape()
            val outline = if (currentShape === RectangleShape) {
                null
            } else {
                currentShape.createOutline(
                    size = size,
                    layoutDirection = layoutDirection,
                    density = this,
                )
            }
            onDrawBehind {
                if (outline != null) {
                    drawOutline(outline = outline, color = containerColor)
                } else {
                    drawRect(color = containerColor)
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        EchoFlowIcon(
            imageVector = icon,
            tint = contentColor,
            modifier = Modifier.size(size = iconSize),
        )
    }

@Composable
fun EchoFlowShapedIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorPair = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    ),
    shape: Shape = CircleShape,
    iconSize: Dp = mDimens.macro1,
    iconPadding: Dp = mDimens.zero,
) =
    EchoFlowShapedIconButton(
        icon = icon,
        onClick = onClick,
        shape = { shape },
        modifier = modifier,
        colors = colors,
        iconSize = iconSize,
        iconPadding = iconPadding,
    )

@Composable
fun EchoFlowShapedIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    shape: () -> Shape,
    modifier: Modifier = Modifier,
    colors: ColorPair = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    ),
    iconSize: Dp = mDimens.macro1,
    iconPadding: Dp = mDimens.zero,
) =
    EchoFlowShapedIconButtonContainer(
        onClick = onClick,
        shape = shape,
        colors = colors,
        modifier = modifier,
    ) {
        EchoFlowIcon(
            imageVector = icon,
            tint = LocalContentColor.current,
            modifier = Modifier
                .size(size = iconSize)
                .then(if (iconPadding > mDimens.zero) Modifier.padding(all = iconPadding) else Modifier),
        )
    }

@Composable
fun EchoFlowShapedIconButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorPair = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    ),
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit,
) =
    EchoFlowShapedIconButtonContainer(
        onClick = onClick,
        shape = { shape },
        modifier = modifier,
        colors = colors,
        content = content,
    )

@Composable
fun EchoFlowShapedIconButtonContainer(
    onClick: () -> Unit,
    shape: () -> Shape,
    modifier: Modifier = Modifier,
    colors: ColorPair = ColorPair(
        container = mColors.primary,
        content = mColors.onPrimary,
    ),
    content: @Composable BoxScope.() -> Unit,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                this.shape = shape()
                clip = true
            }
            .drawBehind {
                drawRect(color = colors.container)
            }
            .clickable(onClick = onClick),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) {
            content()
        }
    }

@Composable
@EchoFlowPreview
private fun EchoFlowIconBoxPreview() =
    Row(
        horizontalArrangement = Arrangement.spacedBy(space = mDimens.micro4),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(all = mDimens.micro4),
    ) {
        EchoFlowIconBox(
            icon = BrokenSolar.ElectronicDevices.TurntableMusicNote,
            modifier = Modifier.size(size = mDimens.macro8),
        )
        EchoFlowIconBox(
            icon = BrokenSolar.ElectronicDevices.TurntableMusicNote,
            shape = mShapes.medium,
            containerColor = mColors.secondaryContainer,
            contentColor = mColors.onSecondaryContainer,
            modifier = Modifier.size(size = mDimens.macro8),
        )
        EchoFlowShapedIconButton(
            icon = BoldSolar.VideoAudioSound.Play,
            onClick = {},
            modifier = Modifier.size(size = mDimens.macro6),
        )
    }
