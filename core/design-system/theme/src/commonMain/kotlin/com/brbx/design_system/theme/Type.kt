package com.brbx.design_system.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import echoflow.core.design_system.theme.generated.resources.Res
import echoflow.core.design_system.theme.generated.resources.gflex_variable
import echoflow.core.design_system.theme.generated.resources.gsans_variable
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

internal object FontVariationAxes {
    const val Weight = "wght"
    const val Width = "wdth"
    const val Roundness = "ROND"
}

internal const val GoogleRond = 100f
internal const val DefaultWidth = 100f
internal val Weights = (100..900 step 100).map(transform = ::FontWeight)
internal val GSansWeightRange = 400..700

@Composable
internal expect fun rememberEchoFlowFontFamily(): FontFamily

@Composable
internal fun rememberVariableFonts(
    resource: FontResource,
    width: Float = DefaultWidth,
    style: FontStyle = FontStyle.Normal,
    includeRoundnessAndWidth: Boolean = true,
    weightRange: IntRange? = null,
): List<Font> = Weights.map { fontWeight ->
    val variationWeight = weightRange?.let { fontWeight.weight.coerceIn(it) } ?: fontWeight.weight
    val settings = buildList {
        add(FontVariation.weight(value = variationWeight))
        if (includeRoundnessAndWidth) {
            add(FontVariation.width(value = width))
            add(FontVariation.Setting(name = FontVariationAxes.Roundness, value = GoogleRond))
        }
    }
    Font(
        resource = resource,
        weight = fontWeight,
        style = style,
        variationSettings = FontVariation.Settings(*settings.toTypedArray()),
    )
}

@Composable
internal fun rememberEchoFlowType(): Typography {
    val fontFamily = rememberEchoFlowFontFamily()

    return remember(key1 = fontFamily) {
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
        )
    }
}

@Composable
internal fun rememberComposeFallbackFontFamily(): FontFamily {
    val gFlexFonts = rememberVariableFonts(
        resource = Res.font.gflex_variable,
        includeRoundnessAndWidth = true,
    )
    val gSansFonts = rememberVariableFonts(
        resource = Res.font.gsans_variable,
        includeRoundnessAndWidth = false,
        weightRange = GSansWeightRange,
    )
    return remember(gFlexFonts, gSansFonts) {
        FontFamily(gFlexFonts + gSansFonts)
    }
}