package com.example.habitloop.data.repository

import android.content.Context
import com.example.habitloop.data.db.HabitDatabaseHelper
import com.example.habitloop.data.model.Habit
import com.example.habitloop.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private val dbHelper = HabitDatabaseHelper(context.applicationContext)
    private val _habitsFlow = MutableStateFlow<List<Habit>>(emptyList())

    init {
        refreshData()
    }

    private fun refreshData() {
        val habits = dbHelper.getAllHabits()
        _habitsFlow.value = habits
    }

    override fun getHabits(): Flow<List<Habit>> = _habitsFlow.asStateFlow()

    override suspend fun addHabit(habit: Habit) {
        withContext(Dispatchers.IO) {
            dbHelper.insertHabit(habit)
            refreshData()
        }
    }

    override suspend fun updateHabit(habit: Habit) {
        withContext(Dispatchers.IO) {
            dbHelper.updateHabit(habit)
            refreshData()
        }
    }

    override suspend fun deleteHabit(habitId: String) {
        withContext(Dispatchers.IO) {
            dbHelper.deleteHabit(habitId)
            refreshData()
        }
    }

    override suspend fun toggleHabitCompletion(habitId: String, dateStr: String) {
        withContext(Dispatchers.IO) {
            dbHelper.toggleCompletion(habitId, dateStr)
            refreshData()
        }
    }

    override suspend fun resetToSampleData() {
        withContext(Dispatchers.IO) {
            dbHelper.resetData()
            refreshData()
        }
    }
}
