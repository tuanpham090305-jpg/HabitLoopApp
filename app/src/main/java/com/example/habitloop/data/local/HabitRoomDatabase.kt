package com.example.habitloop.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.habitloop.data.local.dao.HabitDao
import com.example.habitloop.data.local.entity.HabitCompletionEntity
import com.example.habitloop.data.local.entity.HabitEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@Database(
    entities = [HabitEntity::class, HabitCompletionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HabitRoomDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: HabitRoomDatabase? = null

        fun getDatabase(context: Context): HabitRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitRoomDatabase::class.java,
                    "habitloop_room.db"
                )
                    .addCallback(HabitDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun getSampleData(): Pair<List<HabitEntity>, List<HabitCompletionEntity>> {
            val cal = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val dateToday = dateFormat.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val dateYesterday = dateFormat.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val date2DaysAgo = dateFormat.format(cal.time)

            val habit1Id = UUID.randomUUID().toString()
            val habit2Id = UUID.randomUUID().toString()
            val habit3Id = UUID.randomUUID().toString()

            val sampleHabits = listOf(
                HabitEntity(
                    id = habit1Id,
                    title = "Uống 2 lít nước",
                    description = "Bổ sung đủ nước cho cơ thể khỏe mạnh",
                    colorHex = "#FF0288D1",
                    iconName = "water",
                    reminderTime = "08:00",
                    createdAt = System.currentTimeMillis() - 86400000L * 5,
                    isPinned = true,
                    pinnedAt = System.currentTimeMillis()
                ),
                HabitEntity(
                    id = habit2Id,
                    title = "Tập thể dục 30 phút",
                    description = "Chạy bộ, gym hoặc tập cardio nhẹ nhàng",
                    colorHex = "#FFE65100",
                    iconName = "fitness",
                    reminderTime = "17:30",
                    createdAt = System.currentTimeMillis() - 86400000L * 4,
                    isPinned = false,
                    pinnedAt = 0L
                ),
                HabitEntity(
                    id = habit3Id,
                    title = "Đọc sách 15 trang",
                    description = "Đọc sách phát triển bản thân hoặc chuyên môn",
                    colorHex = "#FF7B1FA2",
                    iconName = "book",
                    reminderTime = "21:00",
                    createdAt = System.currentTimeMillis() - 86400000L * 3,
                    isPinned = true,
                    pinnedAt = System.currentTimeMillis() - 1000L
                )
            )

            val sampleCompletions = listOf(
                HabitCompletionEntity(habitId = habit1Id, dateStr = dateToday),
                HabitCompletionEntity(habitId = habit1Id, dateStr = dateYesterday),
                HabitCompletionEntity(habitId = habit1Id, dateStr = date2DaysAgo),
                HabitCompletionEntity(habitId = habit2Id, dateStr = dateYesterday),
                HabitCompletionEntity(habitId = habit3Id, dateStr = dateToday)
            )

            return Pair(sampleHabits, sampleCompletions)
        }

        private class HabitDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val (sampleHabits, sampleCompletions) = getSampleData()
                        database.habitDao().insertHabits(sampleHabits)
                        database.habitDao().insertCompletions(sampleCompletions)
                    }
                }
            }
        }
    }
}
