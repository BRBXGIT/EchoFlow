package com.brbx.design_system.components.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.lerp
import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Size
import coil3.toBitmap
import com.brbx.core_common.dispatchers.DispatcherQualifier
import com.brbx.design_system.theme.mColors
import com.brbx.design_system.theme.mMotion
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.koin.compose.getKoin
import kotlin.math.cos
import kotlin.math.sin

// TODO review
private const val GridSize = 3
private const val Subdivisions = 14
private const val ActiveSpeed = 0.0008f
private const val IdleSpeed = 0.00012f
private const val ChaosAmplitude = 0.22f

@Immutable
data class MeshPalette(
    val colors: ImmutableList<Color>,
) {
    companion object {
        @Composable
        fun default(): MeshPalette = MeshPalette(
            persistentListOf(
                mColors.primaryContainer,
                mColors.tertiaryContainer,
                mColors.secondaryContainer,
                mColors.surfaceContainerLow,
            )
        )
    }
}

@Composable
fun EchoFlowMeshGradient(
    palette: MeshPalette,
    modifier: Modifier = Modifier,
    isAnimated: Boolean = true,
    overlayAlpha: Float = 0.35f,
    overlayColor: Color = mColors.surfaceContainerLow,
) {
    val colorSpec = mMotion.nonSpatialExtraSlowSpec<Color>()
    val animatedColors = remember(GridSize) {
        List(GridSize * GridSize) { index -> index }
    }.map { index ->
        val sourceColors = palette.colors
        val targetColor = if (sourceColors.isNotEmpty()) {
            sourceColors[index % sourceColors.size]
        } else {
            overlayColor
        }
        animateColorAsState(
            targetValue = targetColor,
            animationSpec = colorSpec,
        )
    }

    val speedMultiplier = animateFloatAsState(
        targetValue = if (isAnimated) ActiveSpeed else IdleSpeed,
        animationSpec = mMotion.softEffectSpec(),
    )

    val phaseState = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastFrameMillis = withFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { frameMillis ->
                val delta = (frameMillis - lastFrameMillis).coerceAtLeast(0L)
                lastFrameMillis = frameMillis
                phaseState.floatValue += delta * speedMultiplier.value
            }
        }
    }

    Box(
        modifier = modifier.drawWithCache {
            val cols = Subdivisions
            val rows = Subdivisions
            val vertexCount = (cols + 1) * (rows + 1)

            val indices = buildTriangleIndices()
            val texCoords = List(vertexCount) { Offset.Zero }
            val paint = Paint()

            val controlOffsets = Array(GridSize * GridSize) { Offset.Zero }
            val controlColors = Array(GridSize * GridSize) { Color.Transparent }

            onDrawBehind {
                val phase = phaseState.floatValue
                val width = size.width
                val height = size.height

                for (gy in 0 until GridSize) {
                    for (gx in 0 until GridSize) {
                        val idx = gy * GridSize + gx
                        val baseX = gx.toFloat() / (GridSize - 1)
                        val baseY = gy.toFloat() / (GridSize - 1)

                        val dx = if (gx == 0 || gx == GridSize - 1) {
                            0f
                        } else {
                            sin(phase * (1.3f + idx * 0.37f) + idx * 1.7f) * ChaosAmplitude
                        }

                        val dy = if (gy == 0 || gy == GridSize - 1) {
                            0f
                        } else {
                            cos(phase * (1.1f + idx * 0.43f) + idx * 2.3f) * ChaosAmplitude
                        }

                        controlOffsets[idx] = Offset(
                            x = (baseX + dx).coerceIn(0f, 1f) * width,
                            y = (baseY + dy).coerceIn(0f, 1f) * height,
                        )
                        controlColors[idx] = animatedColors[idx].value
                    }
                }

                val positions = ArrayList<Offset>(vertexCount)
                val colors = ArrayList<Color>(vertexCount)

                for (r in 0..rows) {
                    val v = r.toFloat() / rows
                    for (c in 0..cols) {
                        val u = c.toFloat() / cols
                        positions.add(sampleMeshOffset(controlOffsets, u, v))
                        colors.add(sampleMeshColor(controlColors, u, v))
                    }
                }

                drawContext.canvas.drawVertices(
                    vertices = Vertices(
                        vertexMode = VertexMode.Triangles,
                        positions = positions,
                        textureCoordinates = texCoords,
                        colors = colors,
                        indices = indices,
                    ),
                    blendMode = BlendMode.Dst,
                    paint = paint,
                )

                if (overlayAlpha > 0f) {
                    drawRect(color = overlayColor.copy(alpha = overlayAlpha))
                }
            }
        }
    )
}

@Composable
fun rememberArtworkMeshPalette(
    posterUrl: String?,
    fallbackPalette: MeshPalette = MeshPalette.default(),
    dispatcher: CoroutineDispatcher = getKoin().get<CoroutineDispatcher>(DispatcherQualifier.Default)
): State<MeshPalette> {
    val context = LocalPlatformContext.current
    val paletteState = remember { mutableStateOf(fallbackPalette) }

    LaunchedEffect(posterUrl, context) {
        if (posterUrl.isNullOrBlank()) {
            paletteState.value = fallbackPalette
            return@LaunchedEffect
        }

        val extracted = withContext(dispatcher) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(posterUrl)
                    .size(Size(16, 16))
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build()

                val result = ImageLoader(context).execute(request)
                if (result is SuccessResult) {
                    val composeBitmap = result.image.toBitmap().asComposeImageBitmap()
                    val pixelArray = IntArray(composeBitmap.width * composeBitmap.height)
                    composeBitmap.readPixels(pixelArray)

                    val dominantColors = pixelArray
                        .asSequence()
                        .distinct()
                        .take(5)
                        .map { Color(it) }
                        .toImmutableList()

                    dominantColors.ifEmpty { null }
                } else {
                    null
                }
            }.getOrNull()
        }

        if (extracted != null) {
            paletteState.value = MeshPalette(extracted)
        }
    }

    return paletteState
}

private fun buildTriangleIndices(cols: Int = Subdivisions, rows: Int = Subdivisions): List<Int> {
    val indices = ArrayList<Int>(cols * rows * 6)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val topLeft = r * (cols + 1) + c
            val topRight = topLeft + 1
            val bottomLeft = (r + 1) * (cols + 1) + c
            val bottomRight = bottomLeft + 1

            indices.add(topLeft)
            indices.add(bottomLeft)
            indices.add(topRight)

            indices.add(topRight)
            indices.add(bottomLeft)
            indices.add(bottomRight)
        }
    }
    return indices
}

private fun smoothstep(t: Float): Float = t * t * (3f - 2f * t)

private fun sampleMeshOffset(
    grid: Array<Offset>,
    u: Float,
    v: Float,
): Offset {
    val scaledU = u * (GridSize - 1)
    val scaledV = v * (GridSize - 1)
    val x0 = scaledU.toInt().coerceIn(0, GridSize - 2)
    val y0 = scaledV.toInt().coerceIn(0, GridSize - 2)
    val tx = smoothstep(scaledU - x0)
    val ty = smoothstep(scaledV - y0)

    val p00 = grid[y0 * GridSize + x0]
    val p10 = grid[y0 * GridSize + (x0 + 1)]
    val p01 = grid[(y0 + 1) * GridSize + x0]
    val p11 = grid[(y0 + 1) * GridSize + (x0 + 1)]

    val top = Offset(
        x = p00.x + (p10.x - p00.x) * tx,
        y = p00.y + (p10.y - p00.y) * tx,
    )
    val bottom = Offset(
        x = p01.x + (p11.x - p01.x) * tx,
        y = p01.y + (p11.y - p01.y) * tx,
    )
    return Offset(
        x = top.x + (bottom.x - top.x) * ty,
        y = top.y + (bottom.y - top.y) * ty,
    )
}

private fun sampleMeshColor(
    grid: Array<Color>,
    u: Float,
    v: Float,
): Color {
    val scaledU = u * (GridSize - 1)
    val scaledV = v * (GridSize - 1)
    val x0 = scaledU.toInt().coerceIn(0, GridSize - 2)
    val y0 = scaledV.toInt().coerceIn(0, GridSize - 2)
    val tx = smoothstep(scaledU - x0)
    val ty = smoothstep(scaledV - y0)

    val c00 = grid[y0 * GridSize + x0]
    val c10 = grid[y0 * GridSize + (x0 + 1)]
    val c01 = grid[(y0 + 1) * GridSize + x0]
    val c11 = grid[(y0 + 1) * GridSize + (x0 + 1)]

    val top = lerp(c00, c10, tx)
    val bottom = lerp(c01, c11, tx)
    return lerp(top, bottom, ty)
}