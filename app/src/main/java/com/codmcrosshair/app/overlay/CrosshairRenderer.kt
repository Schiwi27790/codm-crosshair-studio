package com.codmcrosshair.app.overlay

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import com.codmcrosshair.app.model.CUSTOM_GRID_SIZE
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.CrosshairShape
import com.codmcrosshair.app.model.normalizeCustomPattern
import kotlin.math.roundToInt

/**
 * Draws a [CrosshairConfig] onto any Android Canvas. It is shared by the live
 * overlay window and the Compose previews, so the preview can never drift from
 * what is actually drawn over the game.
 *
 * @param unit pixels per dp (density in the overlay, density * previewScale in the UI)
 * @param alphaScale extra multiplier, used by previews to mirror the window alpha cap
 */
object CrosshairRenderer {
    private const val OUTLINE_COLOR = 0xFF000000.toInt()
    private const val OUTLINE_WIDTH_DP = 1.15f

    /**
     * How far (in dp) the reticle can extend from its center, including stroke and outline.
     * The overlay service uses this to keep the overlay window only as large as the reticle
     * instead of a full-screen translucent layer — much cheaper for the compositor and
     * kinder to in-game FPS.
     */
    fun halfExtentDp(config: CrosshairConfig): Float {
        val arm = config.size.coerceAtLeast(1f)
        val gap = config.gap.coerceAtLeast(0f)
        val thick = config.thickness.coerceAtLeast(0.5f)
        val dot = config.dotSize.coerceAtLeast(0.8f)
        val outline = if (config.outline) OUTLINE_WIDTH_DP else 0f
        val strokeEdge = thick / 2f + outline
        val dotEdge = dot + outline
        val arms = gap + arm + strokeEdge
        val tickHalf = maxOf(thick * 0.95f, 1.4f)
        return when (config.shape) {
            CrosshairShape.DOT -> dotEdge
            CrosshairShape.HALO -> maxOf(arm + strokeEdge, dotEdge)
            CrosshairShape.CHEVRON -> maxOf(gap + arm * 0.8f, arm * 0.9f) + strokeEdge
            CrosshairShape.RANGE -> gap + arm + maxOf(strokeEdge, tickHalf + outline)
            CrosshairShape.QUAD_DOT -> maxOf(gap + arm, dotEdge) + maxOf(dot * 0.75f, thick * 0.6f) + outline
            CrosshairShape.CUSTOM -> arm + outline * 2f + 1f
            else -> maxOf(arms, dotEdge)
        }
    }

    fun draw(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        config: CrosshairConfig,
        unit: Float,
        alphaScale: Float = 1f
    ) {
        val alpha = (config.opacity.coerceIn(0.05f, 1f) * alphaScale.coerceIn(0f, 1f)).coerceIn(0f, 1f)
        val mainColor = withAlpha(config.color, alpha)
        val outlineColor = withAlpha(OUTLINE_COLOR, alpha)
        val outlinePx = if (config.outline) OUTLINE_WIDTH_DP * unit else 0f
        val arm = config.size.coerceAtLeast(1f) * unit
        val thick = config.thickness.coerceAtLeast(0.5f) * unit
        val gap = config.gap.coerceAtLeast(0f) * unit
        val dot = config.dotSize.coerceAtLeast(0.8f) * unit

        val strokes = Path()
        val customPath = Path()
        val rings = ArrayList<FloatArray>(1) // cx, cy, radius
        val dots = ArrayList<FloatArray>(2) // cx, cy, radius

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            strokes.moveTo(cx + x1, cy + y1)
            strokes.lineTo(cx + x2, cy + y2)
        }

        // An arm starts at `gap` from the center and runs outward for `arm` pixels.
        fun arm(dx: Float, dy: Float) {
            line(dx * gap, dy * gap, dx * (gap + arm), dy * (gap + arm))
        }

        fun centerDot(radius: Float = dot) {
            dots.add(floatArrayOf(cx, cy, radius))
        }

        fun classicArms() {
            arm(1f, 0f)
            arm(-1f, 0f)
            arm(0f, 1f)
            arm(0f, -1f)
        }

        when (config.shape) {
            CrosshairShape.CLASSIC -> classicArms()

            CrosshairShape.DOT -> centerDot()

            CrosshairShape.CROSS_DOT -> {
                classicArms()
                centerDot()
            }

            CrosshairShape.HALO -> {
                rings.add(floatArrayOf(cx, cy, arm))
                centerDot()
            }

            CrosshairShape.T_SHAPE -> {
                arm(-1f, 0f)
                arm(1f, 0f)
                arm(0f, 1f)
                centerDot()
            }

            CrosshairShape.X_SHAPE -> {
                val d = 0.70710678f
                arm(d, d)
                arm(-d, d)
                arm(d, -d)
                arm(-d, -d)
                centerDot()
            }

            CrosshairShape.CHEVRON -> {
                val apexY = -(gap + arm * 0.8f)
                val baseY = -gap
                val halfWidth = arm * 0.9f
                strokes.moveTo(cx - halfWidth, cy + baseY)
                strokes.lineTo(cx, cy + apexY)
                strokes.lineTo(cx + halfWidth, cy + baseY)
                centerDot()
            }

            CrosshairShape.RANGE -> {
                classicArms()
                val tickHalf = maxOf(thick * 0.95f, 1.4f * unit)
                for (fraction in floatArrayOf(0.55f, 0.9f)) {
                    val offset = gap + arm * fraction
                    line(offset, -tickHalf, offset, tickHalf)
                    line(-offset, -tickHalf, -offset, tickHalf)
                }
                centerDot()
            }

            CrosshairShape.RING_CROSS -> {
                classicArms()
                rings.add(floatArrayOf(cx, cy, gap + arm * 0.72f))
                centerDot()
            }

            CrosshairShape.BRACKETS -> {
                val d = gap + arm
                val len = maxOf(arm * 0.55f, thick * 2f)
                strokes.moveTo(cx - d, cy - d + len)
                strokes.lineTo(cx - d, cy - d)
                strokes.lineTo(cx - d + len, cy - d)
                strokes.moveTo(cx + d, cy - d + len)
                strokes.lineTo(cx + d, cy - d)
                strokes.lineTo(cx + d - len, cy - d)
                strokes.moveTo(cx - d, cy + d - len)
                strokes.lineTo(cx - d, cy + d)
                strokes.lineTo(cx - d + len, cy + d)
                strokes.moveTo(cx + d, cy + d - len)
                strokes.lineTo(cx + d, cy + d)
                strokes.lineTo(cx + d - len, cy + d)
                centerDot()
            }

            CrosshairShape.DIAMOND -> {
                val r = gap + arm
                strokes.moveTo(cx, cy - r)
                strokes.lineTo(cx + r, cy)
                strokes.lineTo(cx, cy + r)
                strokes.lineTo(cx - r, cy)
                strokes.close()
                centerDot()
            }

            CrosshairShape.TRIANGLE -> {
                val r = gap + arm
                val half = r * 0.9f
                val baseY = r * 0.72f
                strokes.moveTo(cx, cy - r)
                strokes.lineTo(cx + half, cy + baseY)
                strokes.lineTo(cx - half, cy + baseY)
                strokes.close()
                centerDot()
            }

            CrosshairShape.SPLIT_CROSS -> {
                fun split(dx: Float, dy: Float) {
                    line(dx * gap, dy * gap, dx * (gap + arm * 0.34f), dy * (gap + arm * 0.34f))
                    line(dx * (gap + arm * 0.62f), dy * (gap + arm * 0.62f), dx * (gap + arm), dy * (gap + arm))
                }
                split(1f, 0f)
                split(-1f, 0f)
                split(0f, 1f)
                split(0f, -1f)
                centerDot()
            }

            CrosshairShape.QUAD_DOT -> {
                val r = gap + arm
                val outer = maxOf(dot * 0.75f, thick * 0.6f)
                dots.add(floatArrayOf(cx + r, cy, outer))
                dots.add(floatArrayOf(cx - r, cy, outer))
                dots.add(floatArrayOf(cx, cy + r, outer))
                dots.add(floatArrayOf(cx, cy - r, outer))
                centerDot()
            }

            CrosshairShape.CUSTOM -> {
                val pattern = normalizeCustomPattern(config.customPattern)
                val pitch = arm * 2f / CUSTOM_GRID_SIZE
                val half = CUSTOM_GRID_SIZE / 2
                for (row in 0 until CUSTOM_GRID_SIZE) {
                    for (col in 0 until CUSTOM_GRID_SIZE) {
                        if (pattern[row * CUSTOM_GRID_SIZE + col] == '#') {
                            val left = cx + (col - half) * pitch - pitch / 2f
                            val top = cy + (row - half) * pitch - pitch / 2f
                            customPath.addRect(left, top, left + pitch, top + pitch, Path.Direction.CW)
                        }
                    }
                }
            }
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1) Ring strokes
        if (rings.isNotEmpty()) {
            paint.style = Paint.Style.STROKE
            for (ring in rings) {
                if (outlinePx > 0f) {
                    paint.color = outlineColor
                    paint.strokeWidth = thick + outlinePx * 2f
                    canvas.drawCircle(ring[0], ring[1], ring[2], paint)
                }
                paint.color = mainColor
                paint.strokeWidth = thick
                canvas.drawCircle(ring[0], ring[1], ring[2], paint)
            }
        }

        // 2) Arm / chevron strokes. The outline pass first, then the colored body.
        if (!strokes.isEmpty) {
            paint.style = Paint.Style.STROKE
            paint.strokeJoin = Paint.Join.MITER
            if (outlinePx > 0f) {
                paint.color = outlineColor
                paint.strokeWidth = thick + outlinePx * 2f
                paint.strokeCap = Paint.Cap.SQUARE
                canvas.drawPath(strokes, paint)
            }
            paint.color = mainColor
            paint.strokeWidth = thick
            paint.strokeCap = Paint.Cap.BUTT
            canvas.drawPath(strokes, paint)
        }

        // 3) Filled custom-grid rects. Outline pass first so adjacent cells merge cleanly.
        if (!customPath.isEmpty) {
            if (outlinePx > 0f) {
                paint.style = Paint.Style.STROKE
                paint.strokeJoin = Paint.Join.MITER
                paint.strokeWidth = outlinePx * 2f
                paint.color = outlineColor
                canvas.drawPath(customPath, paint)
            }
            paint.style = Paint.Style.FILL
            paint.color = mainColor
            canvas.drawPath(customPath, paint)
        }

        // 4) Filled dots, drawn last so the center dot always stays visible.
        if (dots.isNotEmpty()) {
            paint.style = Paint.Style.FILL
            for (d in dots) {
                if (outlinePx > 0f) {
                    paint.color = outlineColor
                    canvas.drawCircle(d[0], d[1], d[2] + outlinePx, paint)
                }
                paint.color = mainColor
                canvas.drawCircle(d[0], d[1], d[2], paint)
            }
        }
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (a shl 24)
    }
}
