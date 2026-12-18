package com.codmcrosshair.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.codmcrosshair.app.overlay.CrosshairOverlayService
import com.codmcrosshair.app.ui.CrosshairStudioApp
import com.codmcrosshair.app.ui.theme.CrosshairStudioTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The UI is always dark, so force light system-bar icons regardless of the
        // phone's day/night setting.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CrosshairStudioTheme {
                CrosshairStudioApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Tell the overlay service our own UI is in front so it hides the crosshair
        // instead of drawing on top of our controls.
        CrosshairOverlayService.setAppForeground(this, true)
    }

    override fun onPause() {
        CrosshairOverlayService.setAppForeground(this, false)
        super.onPause()
    }
}
