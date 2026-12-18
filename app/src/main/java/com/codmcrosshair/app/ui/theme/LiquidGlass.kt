package com.codmcrosshair.app.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** When true the app renders the Liquid Glass surface treatment. Defaults to on. */
val LocalLiquidGlass = compositionLocalOf { true }

/**
 * Liquid Glass surface: translucent tinted fill, a diagonal light sheen and a bright
 * prismatic rim. Purely GPU-light gradients (no real-time blur pass) so it stays smooth
 * on low-end phones. Falls back to the original flat panel when Liquid Glass is off.
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape,
    tint: Color = Panel,
    fallbackBorder: Color = Stroke,
    highlight: Color = Color.White,
    selected: Boolean = false,
    baseAlpha: Float = 1f
): Modifier {
    if (!LocalLiquidGlass.current) {
        return this
            .clip(shape)
            .background(tint)
            .border(1.dp, fallbackBorder, shape)
    }

    val topColor: Color
    val bottomColor: Color
    if (selected) {
        topColor = highlight.copy(alpha = (0.88f * baseAlpha).coerceIn(0f, 1f))
        bottomColor = highlight.copy(alpha = (0.68f * baseAlpha).coerceIn(0f, 1f))
    } else {
        topColor = Color(0xFF162841).copy(alpha = (0.78f * baseAlpha).coerceIn(0f, 1f))
        bottomColor = Color(0xFF0A121F).copy(alpha = (0.64f * baseAlpha).coerceIn(0f, 1f))
    }

    val sheen = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f * baseAlpha),
            Color.White.copy(alpha = 0.04f * baseAlpha),
            highlight.copy(alpha = 0.10f * baseAlpha),
            Color.White.copy(alpha = 0.07f * baseAlpha)
        )
    )
    val rim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.78f),
            highlight.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.18f),
            Color.White.copy(alpha = 0.42f)
        )
    )

    return this
        .clip(shape)
        .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
        .background(sheen)
        .border(1.dp, rim, shape)
}

/**
 * Full-screen animated backdrop: deep space blue with four slowly drifting colour orbs
 * that show through the translucent Liquid Glass cards. The animation is consumed only
 * in the draw phase, so it invalidates drawing without recomposing the app tree.
 */
@Composable
fun LiquidGlassBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "liquidGlass")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier) {
        drawRect(Color(0xFF05080F))
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val m = maxOf(w, h)
        val t = phase * 2f * PI.toFloat()

        fun orb(color: Color, baseX: Float, baseY: Float, radiusFactor: Float, phaseX: Float, phaseY: Float) {
            val cx = w * (baseX + 0.10f * cos(t + phaseX))
            val cy = h * (baseY + 0.07f * sin(t + phaseY))
            val r = m * radiusFactor
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 0.50f),
                        color.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )
        }

        orb(Color(0xFF35E0FF), 0.18f, 0.16f, 0.62f, 0f, 0.6f)
        orb(Color(0xFF8B5CFF), 0.88f, 0.28f, 0.54f, 1.6f, 2.1f)
        orb(Color(0xFFFF3D8B), 0.26f, 0.78f, 0.52f, 2.8f, 1.2f)
        orb(Color(0xFF4DFF9A), 0.84f, 0.84f, 0.46f, 4.1f, 3.0f)

        // Soft darkening toward the bottom keeps long lists and labels easy to read.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x00000000), Color(0x2E05080F), Color(0x8005080F))
            )
        )
    }
}
