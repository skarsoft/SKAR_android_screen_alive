package com.gointern.skarscreenalive

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class ScreenAliveTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()

        if (!ScreenAliveController.hasPermission(this)) {
            launchMainActivity()
            return
        }

        if (ScreenAliveController.isActive(this)) {
            ScreenAliveController.disable(this)
        } else {
            ScreenAliveController.enable(this)
        }
        updateTile()
    }

    private fun launchMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val hasPermission = ScreenAliveController.hasPermission(this)
        val isActive = ScreenAliveController.isActive(this)

        tile.state = if (isActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.subtitle = when {
            !hasPermission -> getString(R.string.tile_permission_needed)
            isActive -> getString(R.string.status_on)
            else -> getString(R.string.status_off)
        }
        tile.updateTile()
    }
}
