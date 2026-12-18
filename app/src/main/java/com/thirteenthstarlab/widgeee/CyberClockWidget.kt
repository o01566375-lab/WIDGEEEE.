package com.thirteenthstarlab.widgeee

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews

class CyberClockWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, buildViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH,
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED,
            Intent.ACTION_BATTERY_LOW,
            Intent.ACTION_BATTERY_OKAY -> refreshAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.thirteenthstarlab.widgeee.ACTION_REFRESH"

        private const val COLOR_WHITE = 0xFFFFFFFF.toInt()
        private const val COLOR_CYAN = 0xFF22D3EE.toInt()
        private const val COLOR_RED = 0xFFF87171.toInt()

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CyberClockWidget::class.java)
            )
            if (ids.isNotEmpty()) {
                manager.updateAppWidget(ids, buildViews(context))
            }
        }

        private data class BatteryInfo(val percent: Int, val charging: Boolean)

        private fun readBattery(context: Context): BatteryInfo {
            val intent = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1

            val percent = if (level >= 0 && scale > 0) {
                (level * 100 / scale).coerceIn(0, 100)
            } else {
                0
            }
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            return BatteryInfo(percent, charging)
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_cyber_clock)
            val battery = readBattery(context)

            views.setProgressBar(R.id.battery_bar, 100, battery.percent, false)
            views.setTextViewText(R.id.battery_text, "${battery.percent}%")
            views.setTextViewText(R.id.battery_label, if (battery.charging) "CHG" else "PWR")
            views.setTextColor(
                R.id.battery_text,
                when {
                    battery.charging -> COLOR_CYAN
                    battery.percent <= 20 -> COLOR_RED
                    else -> COLOR_WHITE
                }
            )

            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openApp)

            val refresh = PendingIntent.getBroadcast(
                context,
                1,
                Intent(context, CyberClockWidget::class.java).apply {
                    action = ACTION_REFRESH
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.battery_row, refresh)

            return views
        }
    }
}
