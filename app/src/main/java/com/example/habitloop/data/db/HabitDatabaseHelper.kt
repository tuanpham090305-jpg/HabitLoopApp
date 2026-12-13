package com.example.habitloop.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.habitloop.data.model.Habit
import java.util.Calendar

class HabitDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "habitloop.db"
        private const val DATABASE_VERSION = 3

        private const val TABLE_HABITS = "habits"
        private const val COLUMN_HABIT_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_COLOR_HEX = "color_hex"
        private const val COLUMN_ICON_NAME = "icon_name"
        private const val COLUMN_REMINDER_TIME = "reminder_time"
        private const val COLUMN_CREATED_AT = "created_at"
        private const val COLUMN_IS_PINNED = "is_pinned"
        private const val COLUMN_PINNED_AT = "pinned_at"

        private const val TABLE_COMPLETIONS = "habit_completions"
        private const val COLUMN_COMPLETION_ID = "id"
        private const val COLUMN_COMPLETION_HABIT_ID = "habit_id"
        private const val COLUMN_COMPLETION_DATE = "date_str"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createHabitsTable = """
            CREATE TABLE $TABLE_HABITS (
                $COLUMN_HABIT_ID TEXT PRIMARY KEY,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_COLOR_HEX TEXT,
                $COLUMN_ICON_NAME TEXT,
                $COLUMN_REMINDER_TIME TEXT,
                $COLUMN_CREATED_AT INTEGER,
                $COLUMN_IS_PINNED INTEGER DEFAULT 0,
                $COLUMN_PINNED_AT INTEGER DEFAULT 0
            )
        """.trimIndent()

        val createCompletionsTable = """
            CREATE TABLE $TABLE_COMPLETIONS (
                $COLUMN_COMPLETION_ID TEXT PRIMARY KEY,
                $COLUMN_COMPLETION_HABIT_ID TEXT NOT NULL,
                $COLUMN_COMPLETION_DATE TEXT NOT NULL,
                UNIQUE($COLUMN_COMPLETION_HABIT_ID, $COLUMN_COMPLETION_DATE) ON CONFLICT REPLACE
            )
        """.trimIndent()

        db.execSQL(createHabitsTable)
        db.execSQL(createCompletionsTable)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE_HABITS ADD COLUMN $COLUMN_IS_PINNED INTEGER DEFAULT 0")
                db.execSQL("ALTER TABLE $TABLE_HABITS ADD COLUMN $COLUMN_PINNED_AT INTEGER DEFAULT 0")
            } catch (_: Exception) {
                db.execSQL("DROP TABLE IF EXISTS $TABLE_HABITS")
                db.execSQL("DROP TABLE IF EXISTS $TABLE_COMPLETIONS")
                onCreate(db)
            }
        }
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val cal = Calendar.getInstance()
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())

        val dateToday = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val dateYesterday = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val date2DaysAgo = dateFormat.format(cal.time)

        val samples = listOf(
            Habit(
                title = "Uống 2 lít nước",
                description = "Bổ sung đủ nước cho cơ thể khỏe mạnh",
                colorHex = "#FF0288D1",
                iconName = "water",
                reminderTime = "08:00",
                completedDates = setOf(dateToday, dateYesterday, date2DaysAgo)
            ),
            Habit(
                title = "Tập thể dục 30 phút",
                description = "Chạy bộ, gym hoặc tập cardio nhẹ nhàng",
                colorHex = "#FFE65100",
                iconName = "fitness",
                reminderTime = "17:30",
                completedDates = setOf(dateYesterday, date2DaysAgo)
            ),
            Habit(
                title = "Đọc sách 15 phút",
                description = "Phát triển bản thân và nâng cao kiến thức",
                colorHex = "#FF7B1FA2",
                iconName = "book",
                reminderTime = "21:00",
                completedDates = setOf(dateToday, dateYesterday)
            ),
            Habit(
                title = "Thiền & Thư giãn 10p",
                description = "Giảm căng thẳng và tập trung tâm trí",
                colorHex = "#FF2E7D32",
                iconName = "meditation",
                reminderTime = "06:30",
                completedDates = setOf(dateYesterday)
            )
        )

        samples.forEach { habit ->
            insertHabitInternal(db, habit)
        }
    }

    private fun insertHabitInternal(db: SQLiteDatabase, habit: Habit) {
        val cv = ContentValues().apply {
            put(COLUMN_HABIT_ID, habit.id)
            put(COLUMN_TITLE, habit.title)
            put(COLUMN_DESCRIPTION, habit.description)
            put(COLUMN_COLOR_HEX, habit.colorHex)
            put(COLUMN_ICON_NAME, habit.iconName)
            put(COLUMN_REMINDER_TIME, habit.reminderTime)
            put(COLUMN_CREATED_AT, habit.createdAt)
            put(COLUMN_IS_PINNED, if (habit.isPinned) 1 else 0)
            put(COLUMN_PINNED_AT, habit.pinnedAt)
        }
        db.insert(TABLE_HABITS, null, cv)

        habit.completedDates.forEach { dateStr ->
            val compCv = ContentValues().apply {
                put(COLUMN_COMPLETION_ID, "${habit.id}_$dateStr")
                put(COLUMN_COMPLETION_HABIT_ID, habit.id)
                put(COLUMN_COMPLETION_DATE, dateStr)
            }
            db.insert(TABLE_COMPLETIONS, null, compCv)
        }
    }

    fun getAllHabits(): List<Habit> {
        val habitsList = mutableListOf<Habit>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_HABITS,
            null, null, null, null, null,
            "$COLUMN_IS_PINNED DESC, $COLUMN_PINNED_AT DESC, $COLUMN_CREATED_AT DESC"
        )

        cursor.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(c.getColumnIndexOrThrow(COLUMN_HABIT_ID))
                val title = c.getString(c.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = c.getString(c.getColumnIndexOrThrow(COLUMN_DESCRIPTION)) ?: ""
                val colorHex = c.getString(c.getColumnIndexOrThrow(COLUMN_COLOR_HEX)) ?: "#FF4CAF50"
                val iconName = c.getString(c.getColumnIndexOrThrow(COLUMN_ICON_NAME)) ?: "check"
                val reminderTime = c.getString(c.getColumnIndexOrThrow(COLUMN_REMINDER_TIME)) ?: ""
                val createdAt = c.getLong(c.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                val isPinnedInt = c.getInt(c.getColumnIndexOrThrow(COLUMN_IS_PINNED))
                val pinnedAt = c.getLong(c.getColumnIndexOrThrow(COLUMN_PINNED_AT))

                val completedSet = getCompletionsForHabit(db, id)

                habitsList.add(
                    Habit(
                        id = id,
                        title = title,
                        description = description,
                        colorHex = colorHex,
                        iconName = iconName,
                        reminderTime = reminderTime,
                        createdAt = createdAt,
                        completedDates = completedSet,
                        isPinned = (isPinnedInt == 1),
                        pinnedAt = pinnedAt
                    )
                )
            }
        }
        return habitsList
    }

    private fun getCompletionsForHabit(db: SQLiteDatabase, habitId: String): Set<String> {
        val set = mutableSetOf<String>()
        val cursor = db.query(
            TABLE_COMPLETIONS,
            arrayOf(COLUMN_COMPLETION_DATE),
            "$COLUMN_COMPLETION_HABIT_ID = ?",
            arrayOf(habitId),
            null, null, null
        )

        cursor.use { c ->
            while (c.moveToNext()) {
                set.add(c.getString(c.getColumnIndexOrThrow(COLUMN_COMPLETION_DATE)))
            }
        }
        return set
    }

    fun insertHabit(habit: Habit) {
        val db = writableDatabase
        insertHabitInternal(db, habit)
    }

    fun updateHabit(habit: Habit) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COLUMN_TITLE, habit.title)
            put(COLUMN_DESCRIPTION, habit.description)
            put(COLUMN_COLOR_HEX, habit.colorHex)
            put(COLUMN_ICON_NAME, habit.iconName)
            put(COLUMN_REMINDER_TIME, habit.reminderTime)
            put(COLUMN_IS_PINNED, if (habit.isPinned) 1 else 0)
            put(COLUMN_PINNED_AT, habit.pinnedAt)
        }
        db.update(TABLE_HABITS, cv, "$COLUMN_HABIT_ID = ?", arrayOf(habit.id))
    }

    fun deleteHabit(habitId: String) {
        val db = writableDatabase
        db.delete(TABLE_HABITS, "$COLUMN_HABIT_ID = ?", arrayOf(habitId))
        db.delete(TABLE_COMPLETIONS, "$COLUMN_COMPLETION_HABIT_ID = ?", arrayOf(habitId))
    }

    fun toggleCompletion(habitId: String, dateStr: String) {
        val db = writableDatabase
        val cursor = db.query(
            TABLE_COMPLETIONS,
            arrayOf(COLUMN_COMPLETION_ID),
            "$COLUMN_COMPLETION_HABIT_ID = ? AND $COLUMN_COMPLETION_DATE = ?",
            arrayOf(habitId, dateStr),
            null, null, null
        )

        var exists = false
        cursor.use { c ->
            if (c.moveToFirst()) {
                exists = true
            }
        }

        if (exists) {
            db.delete(
                TABLE_COMPLETIONS,
                "$COLUMN_COMPLETION_HABIT_ID = ? AND $COLUMN_COMPLETION_DATE = ?",
                arrayOf(habitId, dateStr)
            )
        } else {
            val cv = ContentValues().apply {
                put(COLUMN_COMPLETION_ID, "${habitId}_$dateStr")
                put(COLUMN_COMPLETION_HABIT_ID, habitId)
                put(COLUMN_COMPLETION_DATE, dateStr)
            }
            db.insert(TABLE_COMPLETIONS, null, cv)
        }
    }

    fun resetData() {
        val db = writableDatabase
        db.delete(TABLE_HABITS, null, null)
        db.delete(TABLE_COMPLETIONS, null, null)
        seedInitialData(db)
    }
}
