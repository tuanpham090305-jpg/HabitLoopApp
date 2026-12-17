package com.example.habitloop.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.example.habitloop.data.model.Habit

data class HabitWithCompletions(
    @Embedded
    val habit: HabitEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "habit_id"
    )
    val completions: List<HabitCompletionEntity>
) {
    fun toDomain(): Habit {
        val completedDatesSet = completions.map { it.dateStr }.toSet()
        return habit.toDomain(completedDatesSet)
    }
}
