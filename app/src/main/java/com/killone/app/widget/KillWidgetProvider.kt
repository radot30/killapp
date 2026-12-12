package com.killone.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.killone.app.MainActivity
import com.killone.app.R
import com.killone.app.service.KillEngineController
import com.killone.app.system.RamMonitor

class KillWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET_KILL = "com.killone.app.ACTION_WIDGET_KILL"
        const val ACTION_WIDGET_REFRESH = "com.killone.app.ACTION_WIDGET_REFRESH"

        fun requestUpdateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, KillWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(context, KillWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_WIDGET_KILL -> {
                if (KillEngineController.isAccessibilityEnabled(context)) {
                    KillEngineController.startKillAll(context)
                } else {
                    val openIntent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(openIntent)
                }
                requestUpdateAll(context)
            }
            ACTION_WIDGET_REFRESH -> {
                requestUpdateAll(context)
            }
        }
    }

    private fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val ram = RamMonitor.getRamInfo(context)
        val pct = (ram.usedPercent * 100).toInt()

        val views = RemoteViews(context.packageName, R.layout.widget_kill_one).apply {
            setTextViewText(R.id.widget_ram_text, "RAM Terpakai $pct%")
            setTextViewText(R.id.widget_ram_sub, "Tersedia ${RamMonitor.formatMb(ram.availableMb)}")

            val killIntent = Intent(context, KillWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_KILL
            }
            val killPending = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                killIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setOnClickPendingIntent(R.id.widget_kill_button, killPending)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val openPending = PendingIntent.getActivity(
                context,
                appWidgetId + 1000,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            setOnClickPendingIntent(R.id.widget_ram_container, openPending)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
