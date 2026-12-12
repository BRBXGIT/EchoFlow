package com.brbx.design_system.components.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.components.utils.ColorPair
import com.brbx.design_system.components.utils.asColorProducer
import com.brbx.design_system.components.utils.rememberWith
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion
import com.brbx.design_system.theme.mTypography

private const val OnPrimaryContainerBgAlpha = 0.16f

object EchoFlowBadgeDefaults {
    val defaultColors: ColorPair
        @Composable @ReadOnlyComposable get() = ColorPair(
            container = mColors.secondaryContainer,
            content = mColors.onSecondaryContainer,
        )

    val onPrimaryContainerColors: ColorPair
        @Composable @ReadOnlyComposable get() = ColorPair(
            container = mColors.onPrimaryContainer.copy(alpha = OnPrimaryContainerBgAlpha),
            content = mColors.onPrimaryContainer,
        )

    val contentPadding: PaddingValues
        @Composable @ReadOnlyComposable get() = PaddingValues(
            horizontal = mDimens.micro4,
            vertical = mDimens.micro1,
        )

    val textStyle: TextStyle
        @Composable @ReadOnlyComposable get() = mTypography.labelSmall.copy(
            fontWeight = FontWeight.Medium,
        )
}

@Composable
fun EchoFlowBadge(
    text: String,
    modifier: Modifier = Modifier,
    colors: ColorPair = EchoFlowBadgeDefaults.defaultColors,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = EchoFlowBadgeDefaults.contentPadding,
    textStyle: TextStyle = EchoFlowBadgeDefaults.textStyle,
) {
    val containerColorState = animateColorAsState(
        targetValue = colors.container,
        animationSpec = mMotion.nonSpatialFastSpec(),
        label = "badge_container_color",
    )
    val contentColorState = animateColorAsState(
        targetValue = colors.content,
        animationSpec = mMotion.nonSpatialFastSpec(),
        label = "badge_content_color",
    )
    val containerColorProducer = containerColorState.rememberWith { asColorProducer() }
    val contentColorProducer = contentColorState.rememberWith { asColorProducer() }

    EchoFlowBadgeImpl(
        text = text,
        containerColor = containerColorProducer,
        contentColor = contentColorProducer,
        modifier = modifier,
        shape = shape,
        contentPadding = contentPadding,
        textStyle = textStyle,
    )
}

@Composable
private fun EchoFlowBadgeImpl(
    text: String,
    containerColor: ColorProducer,
    contentColor: ColorProducer,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = EchoFlowBadgeDefaults.contentPadding,
    textStyle: TextStyle = EchoFlowBadgeDefaults.textStyle,
) =
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawWithCache {
                val outline = if (shape === RectangleShape) {
                    null
                } else {
                    shape.createOutline(
                        size = size,
                        layoutDirection = layoutDirection,
                        density = this,
                    )
                }
                onDrawBehind {
                    val color = containerColor()
                    if (outline != null) {
                        drawOutline(outline = outline, color = color)
                    } else {
                        drawRect(color = color)
                    }
                }
            }
            .padding(paddingValues = contentPadding),
    ) {
        EllipsedText(
            text = text,
            style = textStyle,
            color = contentColor,
        )
    }

@Composable
@EchoFlowPreview
private fun EchoFlowBadgePreview() =
    Row(
        horizontalArrangement = Arrangement.spacedBy(space = mDimens.micro4),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(all = mDimens.micro4),
    ) {
        EchoFlowBadge(text = "Preview")
        EchoFlowBadge(
            text = "P",
            contentPadding = PaddingValues(horizontal = mDimens.micro2, vertical = mDimens.zero),
        )
        EchoFlowBadge(
            text = "Preview",
            colors = EchoFlowBadgeDefaults.onPrimaryContainerColors,
        )
    }
