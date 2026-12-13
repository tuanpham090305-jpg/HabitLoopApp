package com.example.habitloop.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val colorHex: String = "#FF4CAF50",
    val iconName: String = "check",
    val reminderTime: String = "08:00", // "HH:mm" e.g. "08:00", "20:00"
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: Set<String> = emptySet(), // Set of "yyyy-MM-dd"
    val isPinned: Boolean = false,
    val pinnedAt: Long = 0L
) {
    fun isCompletedOn(dateStr: String): Boolean {
        return completedDates.contains(dateStr)
    }

    /**
     * Calculates the current continuous streak up to today (or yesterday if today isn't completed yet)
     */
    fun getCurrentStreak(): Int {
        if (completedDates.isEmpty()) return 0

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()

        val todayStr = dateFormat.format(calendar.time)
        val yesterdayCalendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayStr = dateFormat.format(yesterdayCalendar.time)

        val checkCalendar = when {
            completedDates.contains(todayStr) -> Calendar.getInstance()
            completedDates.contains(yesterdayStr) -> yesterdayCalendar
            else -> return 0
        }

        var streak = 0
        while (true) {
            val dateStr = dateFormat.format(checkCalendar.time)
            if (completedDates.contains(dateStr)) {
                streak++
                checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    /**
     * Calculates the longest continuous streak ever recorded for this habit
     */
    fun getBestStreak(): Int {
        if (completedDates.isEmpty()) return 0

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sortedDates = completedDates.mapNotNull { dateStr ->
            try {
                dateFormat.parse(dateStr)
            } catch (_: Exception) {
                null
            }
        }.sorted()

        if (sortedDates.isEmpty()) return 0

        var maxStreak = 1
        var currentStreak = 1

        for (i in 1 until sortedDates.size) {
            val prev = Calendar.getInstance().apply { time = sortedDates[i - 1] }
            val curr = Calendar.getInstance().apply { time = sortedDates[i] }

            prev.add(Calendar.DAY_OF_YEAR, 1)
            val isNextDay = prev.get(Calendar.YEAR) == curr.get(Calendar.YEAR) &&
                    prev.get(Calendar.DAY_OF_YEAR) == curr.get(Calendar.DAY_OF_YEAR)

            if (isNextDay) {
                currentStreak++
            } else if (sortedDates[i - 1] != sortedDates[i]) {
                currentStreak = 1
            }

            if (currentStreak > maxStreak) {
                maxStreak = currentStreak
            }
        }
        return maxStreak
    }

    /**
     * Gets total completions in the last 7 days
     */
    fun getCompletionsInLast7Days(): Int {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        var count = 0

        for (i in 0 until 7) {
            val dateStr = dateFormat.format(calendar.time)
            if (completedDates.contains(dateStr)) {
                count++
            }
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }
}
