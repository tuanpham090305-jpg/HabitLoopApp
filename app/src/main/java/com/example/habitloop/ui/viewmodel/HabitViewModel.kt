package com.example.habitloop.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitloop.data.model.Habit
import com.example.habitloop.data.preferences.UserPreferencesRepository
import com.example.habitloop.data.repository.HabitRepository
import com.example.habitloop.data.repository.HabitRepositoryImpl
import com.example.habitloop.utils.DateUtils
import com.example.habitloop.widget.HabitWidgetProvider
import com.example.habitloop.work.HabitReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

enum class BottomNavTab(val title: String) {
    HABITS("Thói quen"),
    STATS("Thống kê"),
    SETTINGS("Cài đặt")
}

enum class HabitFilter(val label: String) {
    TODAY("Hôm nay"),
    ALL("Tất cả"),
    COMPLETED("Đã xong")
}

data class HabitUiState(
    val habits: List<Habit> = emptyList(),
    val filteredHabits: List<Habit> = emptyList(),
    val selectedFilter: HabitFilter = HabitFilter.TODAY,
    val selectedTab: BottomNavTab = BottomNavTab.HABITS,
    val searchQuery: String = "",
    val selectedDate: String = DateUtils.getTodayString(),
    val showAddEditDialog: Boolean = false,
    val habitToEdit: Habit? = null,
    val completedCountToday: Int = 0,
    val totalCountToday: Int = 0,
    val todayProgressPercent: Float = 0f,
    val totalActiveStreak: Int = 0,
    val isDarkTheme: Boolean = false
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository = HabitRepositoryImpl(application)
    private val userPreferencesRepository = UserPreferencesRepository(application)

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    private val _selectedFilter = MutableStateFlow(HabitFilter.TODAY)
    private val _selectedTab = MutableStateFlow(BottomNavTab.HABITS)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedDate = MutableStateFlow(DateUtils.getTodayString())
    private val _showAddEditDialog = MutableStateFlow(false)
    private val _habitToEdit = MutableStateFlow<Habit?>(null)
    private val _isDarkTheme = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(HabitUiState())
    val uiState: StateFlow<HabitUiState> = _uiState.asStateFlow()

    init {
        // Schedule WorkManager daily reminders
        HabitReminderWorker.scheduleDailyReminder(application)

        // Observe DataStore for Dark Theme preference
        userPreferencesRepository.isDarkThemeFlow
            .onEach { isDark ->
                _isDarkTheme.value = isDark
            }
            .launchIn(viewModelScope)

        // Observe Room database for Habits list
        repository.getHabits()
            .onEach { habitsList ->
                _habits.value = habitsList
                HabitWidgetProvider.sendUpdateBroadcast(getApplication())
            }
            .launchIn(viewModelScope)

        val filterAndHabitsFlow = combine(
            _habits,
            _selectedFilter,
            _searchQuery,
            _selectedDate,
            _selectedTab
        ) { habits, filter, query, selectedDate, tab ->
            val queryFiltered = if (query.isBlank()) {
                habits
            } else {
                habits.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.description.contains(query, ignoreCase = true)
                }
            }

            val finalFiltered = when (filter) {
                HabitFilter.TODAY -> queryFiltered
                HabitFilter.ALL -> queryFiltered
                HabitFilter.COMPLETED -> queryFiltered.filter { it.isCompletedOn(selectedDate) }
            }.sortedWith(
                compareByDescending<Habit> { it.isPinned }
                    .thenByDescending { it.pinnedAt }
                    .thenByDescending { it.createdAt }
            )

            val totalToday = habits.size
            val completedToday = habits.count { it.isCompletedOn(selectedDate) }
            val progressPercent = if (totalToday > 0) completedToday.toFloat() / totalToday.toFloat() else 0f
            val streakSum = habits.sumOf { it.getCurrentStreak() }

            HabitUiState(
                habits = habits,
                filteredHabits = finalFiltered,
                selectedFilter = filter,
                selectedTab = tab,
                searchQuery = query,
                selectedDate = selectedDate,
                completedCountToday = completedToday,
                totalCountToday = totalToday,
                todayProgressPercent = progressPercent,
                totalActiveStreak = streakSum
            )
        }

        combine(
            filterAndHabitsFlow,
            _showAddEditDialog,
            _habitToEdit,
            _isDarkTheme
        ) { partialState, showDialog, habitToEdit, darkTheme ->
            partialState.copy(
                showAddEditDialog = showDialog,
                habitToEdit = habitToEdit,
                isDarkTheme = darkTheme
            )
        }.onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDarkTheme(enabled)
        }
    }

    fun selectTab(tab: BottomNavTab) {
        _selectedTab.value = tab
    }

    fun toggleHabitCompletion(habitId: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, _selectedDate.value)
            HabitWidgetProvider.sendUpdateBroadcast(getApplication())
        }
    }

    fun setFilter(filter: HabitFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun openAddHabitDialog() {
        _habitToEdit.value = null
        _showAddEditDialog.value = true
    }

    fun openEditHabitDialog(habit: Habit) {
        _habitToEdit.value = habit
        _showAddEditDialog.value = true
    }

    fun dismissAddEditDialog() {
        _showAddEditDialog.value = false
        _habitToEdit.value = null
    }

    fun saveHabit(
        title: String,
        description: String,
        colorHex: String,
        iconName: String,
        reminderTime: String,
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            val currentEdit = _habitToEdit.value
            val now = System.currentTimeMillis()
            val pinnedAt = if (isPinned) {
                if (currentEdit?.isPinned == true && currentEdit.pinnedAt > 0L) {
                    currentEdit.pinnedAt
                } else {
                    now
                }
            } else {
                0L
            }

            if (currentEdit != null) {
                val updated = currentEdit.copy(
                    title = title.trim(),
                    description = description.trim(),
                    colorHex = colorHex,
                    iconName = iconName,
                    reminderTime = reminderTime,
                    isPinned = isPinned,
                    pinnedAt = pinnedAt
                )
                repository.updateHabit(updated)
            } else {
                val newHabit = Habit(
                    title = title.trim(),
                    description = description.trim(),
                    colorHex = colorHex,
                    iconName = iconName,
                    reminderTime = reminderTime,
                    isPinned = isPinned,
                    pinnedAt = pinnedAt
                )
                repository.addHabit(newHabit)
            }
            HabitWidgetProvider.sendUpdateBroadcast(getApplication())
            dismissAddEditDialog()
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            HabitWidgetProvider.sendUpdateBroadcast(getApplication())
            if (_habitToEdit.value?.id == habitId) {
                dismissAddEditDialog()
            }
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            repository.resetToSampleData()
            HabitWidgetProvider.sendUpdateBroadcast(getApplication())
        }
    }
}
