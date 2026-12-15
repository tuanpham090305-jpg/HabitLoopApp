package com.example.habitloop.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.habitloop.ui.viewmodel.BottomNavTab

sealed class BottomNavItem {
    data class TabItem(
        val tab: BottomNavTab,
        val icon: ImageVector,
        val label: String,
    ) : BottomNavItem()

    data class ActionItem(
        val id: String,
        val icon: ImageVector,
        val label: String,
        val onClick: () -> Unit,
    ) : BottomNavItem()
}

@Composable
fun HabitBottomNavigationBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    onAddHabitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        BottomNavItem.TabItem(BottomNavTab.HABITS, Icons.Default.CheckCircle, "Thói quen"),
        BottomNavItem.TabItem(BottomNavTab.STATS, Icons.Default.BarChart, "Thống kê"),
        BottomNavItem.ActionItem("add_habit", Icons.Default.AddCircle, "Thêm thói quen", onAddHabitClick),
        BottomNavItem.TabItem(BottomNavTab.SETTINGS, Icons.Default.Settings, "Cài đặt"),
    )

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
    ) {
        items.forEach { item ->
            when (item) {
                is BottomNavItem.TabItem -> {
                    val isSelected = item.tab == selectedTab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onTabSelected(item.tab) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
                is BottomNavItem.ActionItem -> {
                    NavigationBarItem(
                        selected = false,
                        onClick = item.onClick,
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        }
    }
}
