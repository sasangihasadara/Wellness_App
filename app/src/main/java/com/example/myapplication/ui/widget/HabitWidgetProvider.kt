package com.example.myapplication.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.myapplication.R
import com.example.myapplication.data.Repository
import com.example.myapplication.ui.MainActivity

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widgets
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    companion object {

        private fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val repo = Repository.get(context)
            val percent = repo.dayProgressPercent()

            val rv = RemoteViews(context.packageName, R.layout.widget_habit).apply {
                setTextViewText(R.id.tvWidgetTitle, context.getString(R.string.widget_title))
                setTextViewText(R.id.tvWidgetProgress, "$percent% complete")

                // Tap opens the app
                val pi = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.tvWidgetProgress, pi)
            }

            mgr.updateAppWidget(appWidgetId, rv)
        }

        /** Call this after you change habits/progress to refresh all widgets */
        fun updateAllWidgets(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val cn = ComponentName(context, HabitWidgetProvider::class.java)
            val ids = mgr.getAppWidgetIds(cn)
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }
    }
}
