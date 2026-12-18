package com.codmcrosshair.app.overlay

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build

object OverlaySpec {
    /**
     * Android 12+ blocks touches that pass through TYPE_APPLICATION_OVERLAY windows
     * unless the window's LayoutParams.alpha is at or below the system's maximum
     * obscuring opacity (0.8 by default). Keeping the window at that alpha lets every
     * tap reach the game underneath; the visible crosshair is therefore capped at
     * this opacity on Android 12+ (and is uncapped on Android 8–11).
     */
    fun maxWindowAlpha(context: Context): Float {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
            val max = try {
                inputManager?.maximumObscuringOpacityForTouch
            } catch (_: Throwable) {
                null
            }
            return (max ?: 0.8f).coerceIn(0.1f, 1f)
        }
        return 1f
    }
}
