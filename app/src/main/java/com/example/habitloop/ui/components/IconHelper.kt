package com.example.habitloop.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

data class HabitIconOption(
    val name: String,
    val icon: ImageVector,
    val label: String
)

object IconHelper {
    val iconOptions = listOf(
        HabitIconOption("water", Icons.Default.WaterDrop, "Nước"),
        HabitIconOption("fitness", Icons.Default.FitnessCenter, "Thể thao"),
        HabitIconOption("run", Icons.AutoMirrored.Filled.DirectionsRun, "Chạy bộ"),
        HabitIconOption("book", Icons.AutoMirrored.Filled.MenuBook, "Đọc sách"),
        HabitIconOption("meditation", Icons.Default.SelfImprovement, "Thiền"),
        HabitIconOption("code", Icons.Default.Code, "Lập trình"),
        HabitIconOption("sleep", Icons.Default.NightlightRound, "Giấc ngủ"),
        HabitIconOption("star", Icons.Default.Star, "Mục tiêu"),
        HabitIconOption("check", Icons.Default.Check, "Hoàn thành")
    )

    fun getIconByName(name: String): ImageVector {
        return iconOptions.find { it.name.equals(name, ignoreCase = true) }?.icon ?: Icons.Default.Check
    }
}
