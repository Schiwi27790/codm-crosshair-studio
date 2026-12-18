package com.codmcrosshair.app.overlay

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.codmcrosshair.app.MainActivity
import com.codmcrosshair.app.R

/**
 * Quick Settings tile: pull down the shade mid-match and toggle the crosshair
 * without leaving the game. If overlay permission is missing, tapping the tile
 * opens the app instead.
 */
class CrosshairTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val tile = qsTile
        when {
            CrosshairOverlayService.isRunning -> {
                CrosshairOverlayService.stop(this)
                tile?.state = Tile.STATE_INACTIVE
            }

            !Settings.canDrawOverlays(this) -> openApp()

            else -> {
                val started = CrosshairOverlayService.start(this)
                if (started) {
                    tile?.state = Tile.STATE_ACTIVE
                } else {
                    openApp()
                }
            }
        }
        tile?.label = getString(R.string.tile_label)
        tile?.updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = if (CrosshairOverlayService.isRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.updateTile()
    }

    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pending = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pending)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
