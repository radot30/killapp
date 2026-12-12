package com.killone.app.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.killone.app.MainActivity

class KillQuickTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileAppearance()
    }

    override fun onClick() {
        super.onClick()
        if (!KillEngineController.isAccessibilityEnabled(this)) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    100,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
            return
        }

        if (KillEngineController.sessionState.value.isRunning) {
            KillEngineController.cancelSession()
        } else {
            KillEngineController.startKillAll(this)
        }
        updateTileAppearance()
    }

    private fun updateTileAppearance() {
        val tile = qsTile ?: return
        val enabled = KillEngineController.isAccessibilityEnabled(this)
        val running = KillEngineController.sessionState.value.isRunning

        tile.state = when {
            !enabled -> Tile.STATE_INACTIVE
            running -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.label = if (running) "Menutup..." else "KillOne"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                !enabled -> "Perlu Izin"
                running -> "Ketuk untuk batal"
                else -> "Tutup Semua"
            }
        }
        tile.updateTile()
    }
}
