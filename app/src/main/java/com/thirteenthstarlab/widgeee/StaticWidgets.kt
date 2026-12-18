package com.thirteenthstarlab.widgeee

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

abstract class StaticWidgetProvider : AppWidgetProvider() {
    abstract val layoutRes: Int
    abstract val rootId: Int

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, layoutRes)
            views.setOnClickPendingIntent(rootId, openApp)
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}

class WideCardWidget : StaticWidgetProvider() {
    override val layoutRes = R.layout.widget_wide_card
    override val rootId = R.id.wide_root
}

class TileWidget : StaticWidgetProvider() {
    override val layoutRes = R.layout.widget_tile
    override val rootId = R.id.tile_root
}
