package com.example.habitloop.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.habitloop.data.db.HabitDatabaseHelper
import com.example.habitloop.utils.DateUtils
import com.example.habitloop.utils.NotificationHelper
import java.util.concurrent.TimeUnit

class HabitReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val dbHelper = HabitDatabaseHelper(context)
            val habits = dbHelper.getAllHabits()
            val todayStr = DateUtils.getTodayString()

            val pendingHabits = habits.filter { !it.isCompletedOn(todayStr) }

            if (pendingHabits.isNotEmpty()) {
                val count = pendingHabits.size
                val firstHabitTitle = pendingHabits.first().title
                val title = "HabitLoop: Đã đến giờ rèn thói quen!"
                val message = if (count == 1) {
                    "Đừng quên hoàn thành: $firstHabitTitle!"
                } else {
                    "Bạn còn $count thói quen chưa hoàn thành hôm nay ($firstHabitTitle,...). Cùng hoàn thành nhé!"
                }

                NotificationHelper.showReminderNotification(context, title, message)
            }
            Result.success()
        } catch (_: Exception) {
            Result.failure()
        }
    }

    companion object {
        private const val WORK_NAME = "habit_daily_reminder_work"

        fun scheduleDailyReminder(context: Context) {
            val reminderRequest = PeriodicWorkRequestBuilder<HabitReminderWorker>(
                12, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                reminderRequest
            )
        }
    }
}
