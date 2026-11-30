package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R
import com.example.data.SoftwareAncController

class SounmaxWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_ANC) {
            val anc = SoftwareAncController.getInstance(context)
            anc.toggle()
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, SounmaxWidgetProvider::class.java))
            onUpdate(context, mgr, ids)
        }
    }

    companion object {
        const val ACTION_TOGGLE_ANC = "com.example.TOGGLE_ANC"

        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_sounmax)
            val anc = SoftwareAncController.getInstance(context)
            val status = if (anc.isActive()) "ANC AAN" else "ANC UIT"
            views.setTextViewText(R.id.widget_status, status)
            views.setTextViewText(R.id.widget_battery, "Batterij: --%")

            val toggle = Intent(context, SounmaxWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_ANC
            }
            val pi = PendingIntent.getBroadcast(context, 0, toggle, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            views.setOnClickPendingIntent(R.id.widget_toggle, pi)

            val open = Intent(context, com.example.MainActivity::class.java)
            val openPi = PendingIntent.getActivity(context, 1, open, PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, openPi)

            manager.updateAppWidget(id, views)
        }
    }
}
