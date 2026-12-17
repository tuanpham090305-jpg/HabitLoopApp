package com.example.habitloop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import android.util.Log
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitloop.ui.components.AddEditHabitDialog
import com.example.habitloop.ui.components.HabitBottomNavigationBar
import com.example.habitloop.ui.components.HabitCalendarStrip
import com.example.habitloop.ui.components.HabitFilterRow
import com.example.habitloop.ui.components.HabitItemCard
import com.example.habitloop.ui.components.ProgressOverviewCard
import com.example.habitloop.ui.screens.SettingsScreen
import com.example.habitloop.ui.screens.StatsScreen
import com.example.habitloop.ui.theme.HabitLoopTheme
import com.example.habitloop.ui.viewmodel.BottomNavTab
import com.example.habitloop.ui.viewmodel.HabitViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: HabitViewModel by viewModels()

    // 1. Callback onCreate: Khởi tạo Activity, thiết lập giao diện Compose
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Callback 1 - onCreate: Activity đang được tạo và khởi tạo UI")
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            HabitLoopTheme(darkTheme = uiState.isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HabitLoopApp(viewModel = viewModel)
                }
            }
        }
    }

    // 2. Callback onStart: Activity chuẩn bị hiển thị cho người dùng
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "Callback 2 - onStart: Activity đã chuẩn bị hiển thị trên màn hình")
    }

    // 3. Callback onResume: Activity đang hiển thị ở foreground và sẵn sàng tương tác
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Callback 3 - onResume: Activity đang hoạt động ở tiền cảnh (foreground)")
    }

    // 4. Callback onPause: Activity tạm dừng tương tác (ví dụ khi mở dialog hệ thống hoặc chuyển app)
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Callback 4 - onPause: Activity tạm dừng tương tác với người dùng")
    }

    // 5. Callback onStop: Activity bị ẩn hoàn toàn khỏi màn hình
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "Callback 5 - onStop: Activity đã bị ẩn khỏi màn hình")
    }

    // 6. Callback onDestroy: Activity bị hủy hoàn toàn giải phóng tài nguyên
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Callback 6 - onDestroy: Activity bị hủy")
    }

    companion object {
        private const val TAG = "MainActivityLifecycle"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitLoopApp(viewModel: HabitViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Loop,
                                contentDescription = "HabitLoop Logo",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "HabitLoop",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    if (uiState.totalActiveStreak > 0) {
                        Row(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFF6D00).copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Fire Streak",
                                tint = Color(0xFFFF6D00),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = uiState.totalActiveStreak.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFF6D00)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            HabitBottomNavigationBar(
                selectedTab = uiState.selectedTab,
                onTabSelected = { tab -> viewModel.selectTab(tab) },
                onAddHabitClick = { viewModel.openAddHabitDialog() },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    BottomNavTab.HABITS -> {
                        HabitsTabScreen(viewModel = viewModel, uiState = uiState)
                    }
                    BottomNavTab.STATS -> {
                        StatsScreen(
                            habits = uiState.habits,
                            totalActiveStreak = uiState.totalActiveStreak
                        )
                    }
                    BottomNavTab.SETTINGS -> {
                        SettingsScreen(
                            isDarkTheme = uiState.isDarkTheme,
                            onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                            onResetData = { viewModel.resetToSampleData() }
                        )
                    }
                }
            }
        }

        // Add / Edit Dialog Modal
        if (uiState.showAddEditDialog) {
            AddEditHabitDialog(
                habitToEdit = uiState.habitToEdit,
                onDismiss = { viewModel.dismissAddEditDialog() },
                onSave = { title, desc, color, icon, reminderTime, isPinned ->
                    viewModel.saveHabit(title, desc, color, icon, reminderTime, isPinned)
                },
                onDelete = { habitId ->
                    viewModel.deleteHabit(habitId)
                }
            )
        }
    }
}

@Composable
fun HabitsTabScreen(
    viewModel: HabitViewModel,
    uiState: com.example.habitloop.ui.viewmodel.HabitUiState
) {
    val pinnedHabits = remember(uiState.filteredHabits) {
        uiState.filteredHabits.filter { it.isPinned }
    }
    val otherHabits = remember(uiState.filteredHabits) {
        uiState.filteredHabits.filter { !it.isPinned }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Dashboard Header Progress Card
        item {
            ProgressOverviewCard(
                completedCount = uiState.completedCountToday,
                totalCount = uiState.totalCountToday,
                progressPercent = uiState.todayProgressPercent,
                totalStreak = uiState.totalActiveStreak,
                selectedDate = uiState.selectedDate
            )
        }

        // Weekly Calendar Strip (Monday T2 to Sunday CN)
        item {
            HabitCalendarStrip(
                selectedDateStr = uiState.selectedDate,
                onDateSelected = { date -> viewModel.setSelectedDate(date) }
            )
        }

        // Filter Chips & Search Bar
        item {
            HabitFilterRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = { filter -> viewModel.setFilter(filter) },
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = { query -> viewModel.setSearchQuery(query) }
            )
        }

        // Habit List or Empty State
        if (uiState.filteredHabits.isEmpty()) {
            item {
                EmptyStateView(
                    searchQuery = uiState.searchQuery,
                    onAddClick = { viewModel.openAddHabitDialog() }
                )
            }
        } else {
            // Section 1: Pinned Habits
            if (pinnedHabits.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Thói quen đã ghim",
                        count = pinnedHabits.size,
                        icon = Icons.Default.PushPin,
                        iconTint = MaterialTheme.colorScheme.primary
                    )
                }
                items(
                    items = pinnedHabits,
                    key = { habit -> habit.id }
                ) { habit ->
                    HabitItemCard(
                        habit = habit,
                        selectedDateStr = uiState.selectedDate,
                        onToggleCompletion = { habitId -> viewModel.toggleHabitCompletion(habitId) },
                        onEditHabit = { habitToEdit -> viewModel.openEditHabitDialog(habitToEdit) }
                    )
                }
            }

            // Section 2: Unpinned Habits
            if (otherHabits.isNotEmpty()) {
                if (pinnedHabits.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        SectionHeader(
                            title = "Thói quen khác",
                            count = otherHabits.size,
                            icon = Icons.AutoMirrored.Filled.List,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(
                    items = otherHabits,
                    key = { habit -> habit.id }
                ) { habit ->
                    HabitItemCard(
                        habit = habit,
                        selectedDateStr = uiState.selectedDate,
                        onToggleCompletion = { habitId -> viewModel.toggleHabitCompletion(habitId) },
                        onEditHabit = { habitToEdit -> viewModel.openEditHabitDialog(habitToEdit) }
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    count: Int,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = iconTint,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun EmptyStateView(
    searchQuery: String,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircleOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (searchQuery.isNotBlank()) "Không tìm thấy thói quen" else "Chưa có thói quen nào",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (searchQuery.isNotBlank())
                    "Không tìm thấy thói quen phù hợp với từ khóa \"$searchQuery\""
                else
                    "Hãy tạo thói quen đầu tiên của bạn để rèn luyện nếp sống tích cực mỗi ngày!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (searchQuery.isBlank()) {
                OutlinedButton(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tạo thói quen mới")
                }
            }
        }
    }
}
