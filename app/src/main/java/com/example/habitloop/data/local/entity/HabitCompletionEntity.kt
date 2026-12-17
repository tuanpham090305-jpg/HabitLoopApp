package com.example.habitloop.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "habit_completions",
    indices = [Index(value = ["habit_id", "date_str"], unique = true)]
)
data class HabitCompletionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "habit_id")
    val habitId: String,
    @ColumnInfo(name = "date_str")
    val dateStr: String
)
