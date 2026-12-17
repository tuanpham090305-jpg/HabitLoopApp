package com.example.habitloop.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.habitloop.data.model.Habit

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "color_hex")
    val colorHex: String,
    @ColumnInfo(name = "icon_name")
    val iconName: String,
    @ColumnInfo(name = "reminder_time")
    val reminderTime: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean,
    @ColumnInfo(name = "pinned_at")
    val pinnedAt: Long
) {
    fun toDomain(completedDates: Set<String>): Habit {
        return Habit(
            id = id,
            title = title,
            description = description,
            colorHex = colorHex,
            iconName = iconName,
            reminderTime = reminderTime,
            createdAt = createdAt,
            completedDates = completedDates,
            isPinned = isPinned,
            pinnedAt = pinnedAt
        )
    }

    companion object {
        fun fromDomain(habit: Habit): HabitEntity {
            return HabitEntity(
                id = habit.id,
                title = habit.title,
                description = habit.description,
                colorHex = habit.colorHex,
                iconName = habit.iconName,
                reminderTime = habit.reminderTime,
                createdAt = habit.createdAt,
                isPinned = habit.isPinned,
                pinnedAt = habit.pinnedAt
            )
        }
    }
}
