package com.brbx.design_system.components.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mShapes
import com.brbx.design_system.theme.mTypography

@Composable
fun EchoFlowSectionCard(
    modifier: Modifier = Modifier,
    shape: Shape = mShapes.extraLarge,
    colors: CardColors = CardDefaults.cardColors(containerColor = mColors.surfaceContainerLow),
    verticalPadding: Dp = mDimens.micro6,
    content: @Composable ColumnScope.() -> Unit,
) =
    Card(
        shape = shape,
        colors = colors,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (verticalPadding > mDimens.zero) Modifier.padding(vertical = verticalPadding) else Modifier),
            content = content,
        )
    }

@Composable
@EchoFlowPreview
private fun EchoFlowSectionCardPreview() =
    EchoFlowSectionCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = mDimens.micro8),
    ) {
        Text(
            text = "Section Title",
            style = mTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = mDimens.micro8, vertical = mDimens.micro2),
        )
        Text(
            text = "Section description inside EchoFlowSectionCard",
            style = mTypography.bodyMedium,
            color = mColors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = mDimens.micro8, vertical = mDimens.micro2),
        )
    }
