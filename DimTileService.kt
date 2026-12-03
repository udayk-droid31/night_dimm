package com.nightdim.app

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

/** Quick Settings tile that switches the dimmer on and off. */
class DimTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val service = DimAccessibilityService.instance
        if (service == null) {
            // Accessibility service not switched on yet: open the app to guide the user.
            openApp()
            return
        }
        Prefs.setEnabled(this, !Prefs.enabled(this))
        service.refresh()
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val on = DimAccessibilityService.instance != null && Prefs.enabled(this)
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    @Suppress("DEPRECATION")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            )
        } else {
            startActivityAndCollapse(intent)
        }
    }

    companion object {
        /** Asks the system to refresh the tile's on/off look. */
        fun requestRefresh(context: Context) {
            try {
                TileService.requestListeningState(
                    context,
                    ComponentName(context, DimTileService::class.java)
                )
            } catch (e: Exception) {
                Log.w("NightDim", "Tile refresh failed", e)
            }
        }
    }
}
