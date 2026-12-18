package com.codmcrosshair.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairShape
import com.codmcrosshair.app.overlay.CrosshairRenderer
import com.codmcrosshair.app.overlay.OverlaySpec

/**
 * A live preview of the crosshair drawn on top of a stylized FPS scene.
 * It calls the exact same [CrosshairRenderer] as the overlay service, and applies
 * the same Android 12+ window-alpha cap, so the preview is colour-accurate.
 */
@Composable
fun CrosshairPreview(
    config: CrosshairConfig,
    modifier: Modifier = Modifier,
    previewScale: Float = 1f,
    rounded: Dp = 18.dp,
    applyOffset: Boolean = true
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val alphaCap = remember(context) { OverlaySpec.maxWindowAlpha(context) }
    // The arena backdrop is expensive to paint (gradients, skyline, grid, target) and
    // never changes between frames. Cache it as a bitmap per preview size so dragging a
    // slider only repaints the tiny crosshair instead of the whole background.
    val backdropCache = remember { ArenaBackdropCache() }
    Canvas(modifier.clip(RoundedCornerShape(rounded))) {
        val targetW = ceil(size.width).toInt().coerceAtLeast(1)
        val targetH = ceil(size.height).toInt().coerceAtLeast(1)
        val cached = backdropCache.get(targetW, targetH)
        if (cached != null) {
            drawImage(image = cached, topLeft = Offset.Zero)
        } else {
            drawArenaBackdrop()
        }
        val unit = density.density * previewScale
        val dx = if (applyOffset) config.offsetX * unit else 0f
        val dy = if (applyOffset) config.offsetY * unit else 0f
        drawIntoCanvas { canvas ->
            CrosshairRenderer.draw(
                canvas = canvas.nativeCanvas,
                cx = size.width / 2f + dx,
                cy = size.height / 2f + dy,
                config = config,
                unit = unit,
                alphaScale = alphaCap
            )
        }
    }
}

/**
 * Holds one cached arena bitmap per preview composable. Reused while the preview keeps
 * the same pixel size; replaced when the layout size changes.
 */
private class ArenaBackdropCache {
    private var bitmap: ImageBitmap? = null
    private var width = 0
    private var height = 0

    fun get(targetWidth: Int, targetHeight: Int): ImageBitmap? {
        if (targetWidth <= 0 || targetHeight <= 0) return null
        val cached = bitmap
        if (cached != null && width == targetWidth && height == targetHeight) return cached
        return try {
            val image = ImageBitmap(targetWidth, targetHeight)
            val canvas = androidx.compose.ui.graphics.Canvas(image)
            CanvasDrawScope().draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(targetWidth.toFloat(), targetHeight.toFloat())
            ) {
                drawArenaBackdrop()
            }
            bitmap = image
            width = targetWidth
            height = targetHeight
            image
        } catch (_: Throwable) {
            null
        }
    }
}

/** Small normalized sample config used for shape pickers. */
fun sampleConfigFor(shape: CrosshairShape): CrosshairConfig = when (shape) {
    CrosshairShape.HALO -> CrosshairConfig(
        shape = shape, size = 12f, thickness = 2.4f, gap = 4f, dotSize = 2.2f, outline = true
    )
    CrosshairShape.RANGE -> CrosshairConfig(
        shape = shape, size = 13f, thickness = 2.2f, gap = 5f, dotSize = 2.0f, outline = true
    )
    CrosshairShape.CHEVRON -> CrosshairConfig(
        shape = shape, size = 13f, thickness = 2.6f, gap = 4f, dotSize = 2.2f, outline = true
    )
    CrosshairShape.DOT -> CrosshairConfig(
        shape = shape, size = 12f, thickness = 2.4f, gap = 4f, dotSize = 4.2f, outline = true
    )
    CrosshairShape.CUSTOM -> CrosshairConfig(
        shape = shape, size = 13f, thickness = 2.2f, gap = 4f, dotSize = 2.2f, outline = true
    )
    else -> CrosshairConfig(
        shape = shape, size = 12f, thickness = 2.4f, gap = 4f, dotSize = 2.2f, outline = true
    )
}

/**
 * The simulated gameplay backdrop: a dusk arena with a distant skyline, a perspective
 * floor, cover on both sides and a target silhouette centered under the aim point.
 */
fun DrawScope.drawArenaBackdrop() {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val m = minOf(w, h)
    val horizon = h * 0.57f
    val cx = w * 0.5f
    val cy = h * 0.5f

    // Sky
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color(0xFF102342),
            0.35f to Color(0xFF1C3357),
            0.57f to Color(0xFF5B3A63),
            0.70f to Color(0xFF231F3D),
            1f to Color(0xFF070B14)
        ),
        size = size
    )

    // Warm horizon glow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FF7A59), Color(0x44FF3D8B), Color.Transparent),
            center = Offset(cx, horizon),
            radius = w * 0.62f
        ),
        size = size
    )

    // Sun disc sinking behind the horizon
    val sunR = m * 0.155f
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFE0A8), Color(0xFFFF7A59)),
            startY = horizon - sunR,
            endY = horizon + sunR * 0.3f
        ),
        radius = sunR,
        center = Offset(cx, horizon - sunR * 0.25f)
    )

    // Distant skyline silhouettes
    val skyline = listOf(
        Triple(0.00f, 0.115f, 0.135f),
        Triple(0.105f, 0.075f, 0.085f),
        Triple(0.175f, 0.060f, 0.170f),
        Triple(0.760f, 0.070f, 0.105f),
        Triple(0.825f, 0.080f, 0.165f),
        Triple(0.900f, 0.110f, 0.120f)
    )
    val rimGlow = maxOf(1f, h * 0.004f)
    for ((xf, wf, hf) in skyline) {
        val top = horizon - h * hf
        drawRect(
            color = Color(0xFF0D1A2E),
            topLeft = Offset(w * xf, top),
            size = Size(w * wf, h * hf)
        )
        drawRect(
            color = Color(0x55FF8A5B),
            topLeft = Offset(w * xf, top),
            size = Size(w * wf, rimGlow)
        )
    }

    // Floor
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E2A4A), Color(0xFF0E1729), Color(0xFF05080F)),
            startY = horizon,
            endY = h
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, h - horizon)
    )
    drawLine(
        color = Color(0x66FFB38A),
        start = Offset(0f, horizon),
        end = Offset(w, horizon),
        strokeWidth = rimGlow
    )

    // Perspective grid converging at the horizon center
    val gridColor = Color(0x2935E0FF)
    val gridWidth = maxOf(1f, m * 0.006f)
    for (xf in floatArrayOf(-0.35f, -0.05f, 0.2f, 0.38f, 0.5f, 0.62f, 0.8f, 1.05f, 1.35f)) {
        drawLine(
            color = gridColor,
            start = Offset(cx, horizon),
            end = Offset(w * xf, h),
            strokeWidth = gridWidth
        )
    }
    val depth = h - horizon
    for (t in floatArrayOf(0.18f, 0.32f, 0.46f, 0.60f, 0.76f, 0.94f)) {
        val y = horizon + depth * t * t
        drawLine(
            color = Color(0x2235E0FF),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = gridWidth
        )
    }

    // Foreground cover framing the target
    val barrierColor = Color(0xE60A1322)
    val edgeColor = Color(0x8035E0FF)
    val barrierTop = horizon - h * 0.03f
    val left = Path().apply {
        moveTo(0f, barrierTop)
        lineTo(w * 0.12f, barrierTop)
        lineTo(w * 0.20f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(left, barrierColor)
    drawLine(
        color = edgeColor,
        start = Offset(w * 0.12f, barrierTop),
        end = Offset(w * 0.20f, h),
        strokeWidth = maxOf(1f, m * 0.007f)
    )
    val right = Path().apply {
        moveTo(w, barrierTop)
        lineTo(w * 0.88f, barrierTop)
        lineTo(w * 0.80f, h)
        lineTo(w, h)
        close()
    }
    drawPath(right, barrierColor)
    drawLine(
        color = edgeColor,
        start = Offset(w * 0.88f, barrierTop),
        end = Offset(w * 0.80f, h),
        strokeWidth = maxOf(1f, m * 0.007f)
    )

    // Contact shadow + target dummy silhouette centered on the aim point
    drawOval(
        color = Color(0x72000000),
        topLeft = Offset(cx - m * 0.26f, cy + m * 0.255f),
        size = Size(m * 0.52f, m * 0.085f)
    )
    val body = Color(0xFFC93B3F)
    val bodyDark = Color(0xFF8E222D)

    // Shoulders
    drawRoundRect(
        color = bodyDark,
        topLeft = Offset(cx - m * 0.235f, cy - m * 0.035f),
        size = Size(m * 0.105f, m * 0.21f),
        cornerRadius = CornerRadius(m * 0.04f, m * 0.04f)
    )
    drawRoundRect(
        color = bodyDark,
        topLeft = Offset(cx + m * 0.13f, cy - m * 0.035f),
        size = Size(m * 0.105f, m * 0.21f),
        cornerRadius = CornerRadius(m * 0.04f, m * 0.04f)
    )
    // Torso
    drawRoundRect(
        color = body,
        topLeft = Offset(cx - m * 0.135f, cy - m * 0.085f),
        size = Size(m * 0.27f, m * 0.35f),
        cornerRadius = CornerRadius(m * 0.055f, m * 0.055f)
    )
    // Neck and head
    drawRoundRect(
        color = bodyDark,
        topLeft = Offset(cx - m * 0.04f, cy - m * 0.125f),
        size = Size(m * 0.08f, m * 0.07f),
        cornerRadius = CornerRadius(m * 0.02f, m * 0.02f)
    )
    drawCircle(color = body, radius = m * 0.068f, center = Offset(cx, cy - m * 0.185f))
    // Rim light on the shoulder line
    drawRoundRect(
        color = Color(0x66FFD0A8),
        topLeft = Offset(cx - m * 0.125f, cy - m * 0.08f),
        size = Size(m * 0.25f, m * 0.02f),
        cornerRadius = CornerRadius(m * 0.01f, m * 0.01f)
    )
    // Dark chest plate gives every reticle a readable backdrop
    drawRoundRect(
        color = Color(0xCC2B0E16),
        topLeft = Offset(cx - m * 0.078f, cy - m * 0.035f),
        size = Size(m * 0.156f, m * 0.18f),
        cornerRadius = CornerRadius(m * 0.026f, m * 0.026f)
    )

    // Soft vignette
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color(0x66000000)),
            center = Offset(cx, cy),
            radius = maxOf(w, h) * 0.78f
        ),
        size = size
    )
}
