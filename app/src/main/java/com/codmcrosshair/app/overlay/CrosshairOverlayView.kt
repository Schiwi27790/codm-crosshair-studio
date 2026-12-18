package com.codmcrosshair.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.view.View
import com.codmcrosshair.app.model.CrosshairConfig

/**
 * Small, non-touchable view that paints only the crosshair. All touches fall
 * through to the game below (the window is kept translucent for Android 12+ — see
 * [OverlaySpec.maxWindowAlpha]). The window is sized to the reticle and moved by the
 * service for X/Y offsets, so this view always draws at its own center.
 */
class CrosshairOverlayView(context: Context) : View(context) {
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
        CrosshairRenderer.draw(
            canvas = canvas,
            cx = width / 2f,
            cy = height / 2f,
            config = config,
            unit = resources.displayMetrics.density
        )
    }
}
