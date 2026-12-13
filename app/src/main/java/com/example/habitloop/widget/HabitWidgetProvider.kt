package com.example.habitloop.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.habitloop.MainActivity
import com.example.habitloop.R
import com.example.habitloop.data.db.HabitDatabaseHelper
import com.example.habitloop.utils.DateUtils

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_habit)

            val dbHelper = HabitDatabaseHelper(context)
            val habits = dbHelper.getAllHabits()
            val todayStr = DateUtils.getTodayString()

            val total = habits.size
            val completed = habits.count { it.isCompletedOn(todayStr) }
            val totalStreak = habits.sumOf { it.getCurrentStreak() }
            val percent = if (total > 0) ((completed.toFloat() / total.toFloat()) * 100).toInt() else 0

            views.setTextViewText(R.id.widget_streak, "🔥 $totalStreak")
            views.setTextViewText(R.id.widget_progress_text, "$completed/$total thói quen ($percent%)")
            views.setProgressBar(R.id.widget_progress_bar, 100, percent, false)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun sendUpdateBroadcast(context: Context) {
            val intent = Intent(context, HabitWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(
                ComponentName(context, HabitWidgetProvider::class.java)
            )
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            context.sendBroadcast(intent)
        }
    }
}
