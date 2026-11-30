package com.brbx.design_system.components.components

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mTypography

@Composable
fun EllipsedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = mTypography.bodyLarge,
    color: ColorProducer? = null,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) =
    BasicText(
        color = color,
        modifier = modifier,
        style = style,
        text = text,
        maxLines = maxLines,
        overflow = overflow,
    )

@Composable
@EchoFlowPreview
private fun EllipsedTextPreview() {
    val textColor = mColors.onBackground
    EllipsedText(
        text = "Long text example that should be ellipsed when overflowed",
        style = mTypography.bodyMedium,
        color = { textColor },
        modifier = Modifier.width(180.dp),
    )
}
