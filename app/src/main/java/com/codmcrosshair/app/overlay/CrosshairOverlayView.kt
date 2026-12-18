package com.codmcrosshair.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.view.View
import com.codmcrosshair.app.model.CrosshairConfig

/**
 * Full-screen, non-touchable view that paints only the crosshair. All touches fall
 * through to the game below (the window is kept translucent for Android 12+ — see
 * [OverlaySpec.maxWindowAlpha]).
 */
class CrosshairOverlayView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private var config: CrosshairConfig = CrosshairConfig()

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun updateConfig(newConfig: CrosshairConfig) {
        if (newConfig != config) {
            config = newConfig
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f + config.offsetX * density
        val cy = height / 2f + config.offsetY * density
        CrosshairRenderer.draw(canvas, cx, cy, config, density)
    }
}
