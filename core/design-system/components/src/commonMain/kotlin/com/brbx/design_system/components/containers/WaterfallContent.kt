package com.brbx.design_system.components.containers

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import com.brbx.debug.compose.EchoFlowPreview
import com.brbx.design_system.theme.EchoFlowMotion
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mDimens
import com.brbx.design_system.theme.mMotion

enum class WaterfallDirection {
    Up,
    Down,
}

@Composable
fun <S> WaterfallContent(
    targetState: S,
    modifier: Modifier = Modifier,
    direction: WaterfallDirection = WaterfallDirection.Up,
    contentAlignment: Alignment = Alignment.TopStart,
    clipToBounds: Boolean = true,
    label: String = "WaterfallContent",
    contentKey: (targetState: S) -> Any? = { it },
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit,
) {
    val motion = mMotion
    AnimatedContent(
        targetState = targetState,
        modifier = modifier.then(if (clipToBounds) Modifier.clipToBounds() else Modifier),
        contentAlignment = contentAlignment,
        label = label,
        contentKey = contentKey,
        content = content,
        transitionSpec = {
            waterfallTransition(
                motion = motion,
                direction = direction
            )
        },
    )
}

private fun <S> AnimatedContentTransitionScope<S>.waterfallTransition(
    motion: EchoFlowMotion,
    direction: WaterfallDirection = WaterfallDirection.Up,
): ContentTransform {
    val sign = if (direction == WaterfallDirection.Up) 1 else -1

    val enter = slideInVertically(
        animationSpec = motion.enterStructuralSpec(),
        initialOffsetY = { fullHeight -> fullHeight * sign }
    ) + fadeIn(
        animationSpec = motion.nonSpatialFastSpec()
    )

    val exit = slideOutVertically(
        animationSpec = motion.exitStructuralSpec(),
        targetOffsetY = { fullHeight -> -fullHeight * sign }
    ) + fadeOut(
        animationSpec = motion.nonSpatialFastSpec()
    )

    return (enter togetherWith exit).using(SizeTransform(clip = false))
}

@Composable
@EchoFlowPreview
private fun WaterfallContentPreview() =
    WaterfallContent(
        targetState = "Now Playing",
        modifier = Modifier.padding(all = mDimens.micro4),
    ) { text ->
        Text(
            text = text,
            color = mColors.onBackground,
        )
    }