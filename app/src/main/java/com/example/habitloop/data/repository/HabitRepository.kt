package com.example.habitloop.data.repository

import android.content.Context
import com.example.habitloop.data.local.HabitRoomDatabase
import com.example.habitloop.data.local.entity.HabitCompletionEntity
import com.example.habitloop.data.local.entity.HabitEntity
import com.example.habitloop.data.model.Habit
import com.example.habitloop.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface HabitRepository {
    fun getHabits(): Flow<List<Habit>>
    suspend fun addHabit(habit: Habit)
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(habitId: String)
    suspend fun toggleHabitCompletion(habitId: String, dateStr: String = DateUtils.getTodayString())
    suspend fun resetToSampleData()
}

class HabitRepositoryImpl(context: Context) : HabitRepository {

    private val habitDao = HabitRoomDatabase.getDatabase(context.applicationContext).habitDao()

    override fun getHabits(): Flow<List<Habit>> {
        return habitDao.getAllHabitsWithCompletions().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun addHabit(habit: Habit) {
        withContext(Dispatchers.IO) {
            val habitEntity = HabitEntity.fromDomain(habit)
            habitDao.insertHabit(habitEntity)

            val completionEntities = habit.completedDates.map { dateStr ->
                HabitCompletionEntity(habitId = habit.id, dateStr = dateStr)
            }
            if (completionEntities.isNotEmpty()) {
                habitDao.insertCompletions(completionEntities)
            }
        }
    }

    override suspend fun updateHabit(habit: Habit) {
        withContext(Dispatchers.IO) {
            val habitEntity = HabitEntity.fromDomain(habit)
            habitDao.updateHabit(habitEntity)
        }
    }

    override suspend fun deleteHabit(habitId: String) {
        withContext(Dispatchers.IO) {
            habitDao.deleteHabitCompletions(habitId)
            habitDao.deleteHabit(habitId)
        }
    }

    override suspend fun toggleHabitCompletion(habitId: String, dateStr: String) {
        withContext(Dispatchers.IO) {
            val count = habitDao.getCompletionCount(habitId, dateStr)
            if (count > 0) {
                habitDao.deleteCompletion(habitId, dateStr)
            } else {
                habitDao.insertCompletion(HabitCompletionEntity(habitId = habitId, dateStr = dateStr))
            }
        }
    }

    override suspend fun resetToSampleData() {
        withContext(Dispatchers.IO) {
            val (sampleHabits, sampleCompletions) = HabitRoomDatabase.getSampleData()
            habitDao.deleteAllHabits()
            habitDao.deleteAllCompletions()
            habitDao.insertHabits(sampleHabits)
            habitDao.insertCompletions(sampleCompletions)
        }
    }
}
