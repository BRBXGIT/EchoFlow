package com.brbx.design_system.components.components

import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mTypography

@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    color: ColorProducer? = null,
    enabled: Boolean = true,
    fadeWidth: Dp = 14.dp,
    iterations: Int = Int.MAX_VALUE,
    style: TextStyle = mTypography.bodyLarge,
) {
    if (!enabled) {
        BasicText(
            text = text,
            modifier = modifier.fillMaxWidth(),
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }

    var textWidth by remember(text, style) { mutableIntStateOf(0) }

    BasicText(
        text = text,
        onTextLayout = { layoutResult ->
            textWidth = layoutResult.size.width
        },
        modifier = modifier
            .fillMaxWidth()
            .fadingEdge(
                fadeWidth = fadeWidth,
                isOverflowing = { textWidth > it },
            )
            .basicMarquee(
                iterations = iterations,
                animationMode = MarqueeAnimationMode.Immediately,
            ),
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
    )
}

private fun Modifier.fadingEdge(
    fadeWidth: Dp,
    isOverflowing: (containerWidthPx: Float) -> Boolean,
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithCache {
        val fadePx = fadeWidth.toPx()
        val fadeFraction = if (size.width > 0f) {
            (fadePx / size.width).coerceIn(0f, 0.45f)
        } else {
            0f
        }

        val fadeBrush = Brush.horizontalGradient(
            0f to Color.Transparent,
            fadeFraction to Color.Black,
            (1f - fadeFraction) to Color.Black,
            1f to Color.Transparent,
        )

        onDrawWithContent {
            drawContent()
            if (fadeFraction > 0f && isOverflowing(size.width)) {
                drawRect(
                    brush = fadeBrush,
                    blendMode = BlendMode.DstIn,
                )
            }
        }
    }

@Composable
@EchoFlowPreview
private fun MarqueeTextPreview() {
    val textColor = mColors.onBackground
    Column(
        modifier = Modifier
            .width(180.dp)
            .padding(all = mDimens.micro4),
        verticalArrangement = Arrangement.spacedBy(mDimens.micro4),
    ) {
        MarqueeText(
            text = "143 ways to lose yourself (Marquee Enabled)",
            color = { textColor },
            enabled = true,
        )
        MarqueeText(
            text = "143 ways to lose yourself (Marquee Disabled)",
            color = { textColor },
            enabled = false,
        )
    }
}