package com.brbx.design_system.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import echoflow.core.design_system.theme.generated.resources.Res
import java.net.URI
import java.nio.ByteBuffer
import android.graphics.fonts.Font as PlatformFont
import android.graphics.fonts.FontFamily as PlatformFontFamily
import android.graphics.fonts.FontStyle as PlatformFontStyle

private const val AndroidAssetPrefix = "file:///android_asset/"
private const val GFlexResourcePath = "font/gflex_variable.ttf"
private const val GSansResourcePath = "font/gsans_variable.ttf"

@Composable
internal actual fun rememberEchoFlowFontFamily(): FontFamily {
    if (LocalInspectionMode.current || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        return rememberComposeFallbackFontFamily()
    }

    val fontUris = remember {
        try {
            Res.getUri(GFlexResourcePath) to Res.getUri(GSansResourcePath)
        } catch (_: Exception) {
            null
        }
    } ?: return rememberComposeFallbackFontFamily()

    return remember(fontUris) {
        val (primaryUri, fallbackUri) = fontUris
        FontFamily(
            Weights.map { fontWeight ->
                EchoFlowFallbackAndroidFont(
                    primaryUri = primaryUri,
                    fallbackUri = fallbackUri,
                    weight = fontWeight,
                )
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private class EchoFlowFallbackAndroidFont(
    val primaryUri: String,
    val fallbackUri: String,
    override val weight: FontWeight,
) : AndroidFont(
    loadingStrategy = FontLoadingStrategy.Blocking,
    typefaceLoader = EchoFlowFallbackTypefaceLoader,
    variationSettings = FontVariation.Settings(),
) {
    override val style: FontStyle = FontStyle.Normal

    override fun equals(other: Any?): Boolean =
        this === other || (
                other is EchoFlowFallbackAndroidFont &&
                        primaryUri == other.primaryUri &&
                        fallbackUri == other.fallbackUri &&
                        weight == other.weight
                )

    override fun hashCode(): Int {
        var result = primaryUri.hashCode()
        result = 31 * result + fallbackUri.hashCode()
        result = 31 * result + weight.hashCode()
        return result
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private object EchoFlowFallbackTypefaceLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? {
        val echoFont = font as? EchoFlowFallbackAndroidFont ?: return null
        return runCatching {
            val weight = echoFont.weight.weight
            val primary = buildPlatformFont(
                context = context,
                uri = echoFont.primaryUri,
                weight = weight,
                variationSettings = "'${FontVariationAxes.Weight}' $weight, '${FontVariationAxes.Width}' $DefaultWidth, '${FontVariationAxes.Roundness}' $GoogleRond",
            )
            val fallback = buildPlatformFont(
                context = context,
                uri = echoFont.fallbackUri,
                weight = weight,
                variationSettings = "'${FontVariationAxes.Weight}' ${weight.coerceIn(GSansWeightRange)}",
            )
            Typeface.CustomFallbackBuilder(PlatformFontFamily.Builder(primary).build())
                .addCustomFallback(PlatformFontFamily.Builder(fallback).build())
                .setSystemFallback("sans-serif")
                .build()
        }.getOrNull()
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Nothing {
        throw UnsupportedOperationException("EchoFlowFallbackAndroidFont uses blocking loading.")
    }

    private fun buildPlatformFont(
        context: Context,
        uri: String,
        weight: Int,
        variationSettings: String,
    ): PlatformFont {
        val builder = if (uri.startsWith(AndroidAssetPrefix)) {
            PlatformFont.Builder(context.assets, uri.removePrefix(AndroidAssetPrefix))
        } else {
            val bytes = URI(uri).toURL().openStream().use { it.readBytes() }
            val buffer = ByteBuffer.allocateDirect(bytes.size).put(bytes).apply { rewind() }
            PlatformFont.Builder(buffer)
        }
        return builder
            .setWeight(weight)
            .setSlant(PlatformFontStyle.FONT_SLANT_UPRIGHT)
            .setFontVariationSettings(variationSettings)
            .build()
    }
}