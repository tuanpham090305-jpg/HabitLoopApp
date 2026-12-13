package com.example.habitloop.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayItem(
    val dateStr: String, // "yyyy-MM-dd"
    val dayOfWeekName: String, // "T2", "T3", "T4", "T5", "T6", "T7", "CN"
    val dayOfMonth: String, // "24"
    val isToday: Boolean,
    val date: Date
)

object DateUtils {
    private val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayOfMonthFormat = SimpleDateFormat("d", Locale.getDefault())
    private val displayHeaderFormat = SimpleDateFormat("EEEE, 'ngày' d 'tháng' M", Locale("vi", "VN"))

    fun getTodayString(): String {
        return apiFormat.format(Date())
    }

    fun getFormattedTodayHeader(): String {
        val str = displayHeaderFormat.format(Date())
        return str.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("vi", "VN")) else it.toString() }
    }

    fun getFormatDateDisplay(dateStr: String): String {
        if (dateStr == getTodayString()) return "Hôm nay"

        val calYesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayStr = apiFormat.format(calYesterday.time)
        if (dateStr == yesterdayStr) return "Hôm qua"

        return try {
            val date = apiFormat.parse(dateStr)
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            date?.let { format.format(it) } ?: dateStr
        } catch (_: Exception) {
            dateStr
        }
    }

    /**
     * Generates a 7-day strip (Monday to Sunday) centered around today or selected week
     */
    fun getWeekDays(centerDateStr: String = getTodayString()): List<DayItem> {
        val todayStr = getTodayString()
        val calendar = Calendar.getInstance()

        try {
            val centerDate = apiFormat.parse(centerDateStr)
            if (centerDate != null) {
                calendar.time = centerDate
            }
        } catch (_: Exception) {}

        // Set to Monday of the current week
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val daysToMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        calendar.add(Calendar.DAY_OF_YEAR, daysToMonday)

        val result = mutableListOf<DayItem>()
        for (i in 0 until 7) {
            val date = calendar.time
            val dateStr = apiFormat.format(date)
            
            val dayOfWeekName = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "T2"
                Calendar.TUESDAY -> "T3"
                Calendar.WEDNESDAY -> "T4"
                Calendar.THURSDAY -> "T5"
                Calendar.FRIDAY -> "T6"
                Calendar.SATURDAY -> "T7"
                Calendar.SUNDAY -> "CN"
                else -> "T2"
            }

            result.add(
                DayItem(
                    dateStr = dateStr,
                    dayOfWeekName = dayOfWeekName,
                    dayOfMonth = dayOfMonthFormat.format(date),
                    isToday = dateStr == todayStr,
                    date = date
                )
            )
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }
}
