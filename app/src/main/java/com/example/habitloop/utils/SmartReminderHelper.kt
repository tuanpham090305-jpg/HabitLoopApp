package com.example.habitloop.utils

object SmartReminderHelper {

    fun suggestReminderTime(iconName: String, title: String): String {
        val lowerTitle = title.lowercase()

        return when {
            iconName == "water" || lowerTitle.contains("nước") || lowerTitle.contains("sáng") || iconName == "meditation" -> "07:30"
            iconName == "fitness" || iconName == "run" || lowerTitle.contains("tập") || lowerTitle.contains("chạy") -> "17:30"
            iconName == "book" || iconName == "sleep" || lowerTitle.contains("sách") || lowerTitle.contains("ngủ") -> "21:00"
            iconName == "code" || lowerTitle.contains("học") || lowerTitle.contains("lập trình") -> "14:00"
            else -> "20:00"
        }
    }

    fun getSuggestionLabel(timeStr: String): String {
        return when (timeStr) {
            "07:30" -> "Buổi sáng (07:30)"
            "14:00" -> "Buổi trưa (14:00)"
            "17:30" -> "Buổi chiều (17:30)"
            "21:00" -> "Buổi tối (21:00)"
            else -> "Khuyên dùng ($timeStr)"
        }
    }
}
