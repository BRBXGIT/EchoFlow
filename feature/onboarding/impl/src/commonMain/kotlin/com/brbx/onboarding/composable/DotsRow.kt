package com.brbx.onboarding.composable

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion

@Composable
internal fun DotsRow(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) =
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(mDimens.micro3),
    ) {
        repeat(times = pageCount) { current ->
            key(current) {
                Dot(
                    isSelected = current == currentPage,
                )
            }
        }
    }

@Composable
private fun Dot(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedBg by animateColorAsState(
        targetValue = if (isSelected) mColors.primary else mColors.surfaceContainerHigh,
        animationSpec = mMotion.nonSpatialFastSpec(),
        label = "DotColorAnimation",
    )

    Spacer(
        modifier = modifier
            .size(mDimens.micro4)
            .drawBehind {
                drawCircle(color = animatedBg)
            }
    )
}

@EchoFlowPreview
@Composable
private fun DotsRowPreview() =
    DotsRow(pageCount = 3, currentPage = 2)