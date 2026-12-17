package com.example.habitloop.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.habitloop.data.local.entity.HabitCompletionEntity
import com.example.habitloop.data.local.entity.HabitEntity
import com.example.habitloop.data.local.entity.HabitWithCompletions
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits")
    fun getAllHabitsWithCompletions(): Flow<List<HabitWithCompletions>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: String)

    @Query("DELETE FROM habit_completions WHERE habit_id = :habitId")
    suspend fun deleteHabitCompletions(habitId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletions(completions: List<HabitCompletionEntity>)

    @Query("DELETE FROM habit_completions WHERE habit_id = :habitId AND date_str = :dateStr")
    suspend fun deleteCompletion(habitId: String, dateStr: String)

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habit_id = :habitId AND date_str = :dateStr")
    suspend fun getCompletionCount(habitId: String, dateStr: String): Int

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Query("DELETE FROM habit_completions")
    suspend fun deleteAllCompletions()
}
