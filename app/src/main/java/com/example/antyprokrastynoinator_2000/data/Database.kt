package com.example.antyprokrastynoinator_2000.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import com.example.antyprokrastynoinator_2000.R
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.MiniTask
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.utils.parseColorString
import com.example.antyprokrastynoinator_2000.utils.toColorString
import java.time.LocalDateTime
import java.time.ZoneOffset

class Database(private val context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION), TaskDataSource {

    companion object {
        private const val DATABASE_NAME = "prokrastynoinator.db"
        private const val DATABASE_VERSION = 3
        private const val SETTINGS_ROW_ID = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabela Ustawień widoku
        createSettingsTable(db)

        // Tabela priorytetów (level: im mniejszy, tym ważniejszy)
        db.execSQL(
            """
            CREATE TABLE priority (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                priorityName TEXT,
                alarmOn BOOLEAN,
                color TEXT,
                level INTEGER
            )
            """.trimIndent()
        )
        val defaultPriorities = listOf(
            Triple(R.string.priority_very_important, "0xFF8B1E3F", true),
            Triple(R.string.priority_important, "0xFF1E4E79", true),
            Triple(R.string.priority_less_important, "0xFF2E6F95", false)
        )
        defaultPriorities.forEachIndexed { index, (nameRes, color, alarmOn) ->
            db.insert("priority", null, ContentValues().apply {
                put("priorityName", context.getString(nameRes))
                put("color", color)
                put("alarmOn", if (alarmOn) 1 else 0)
                put("level", index + 1)
            })
        }

        // Tabela Zadań (Główna tabela), nie da się usunąć priorytetu gdy ma przypisany task
        db.execSQL(
            """
            CREATE TABLE tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                taskName TEXT,
                description TEXT,
                start_date INTEGER,
                end_date INTEGER,
                priority INTEGER,
                is_done BOOLEAN,
                FOREIGN KEY(priority) REFERENCES priority(id) ON DELETE RESTRICT
            )
            """.trimIndent()
        )

        // Tabela minitasków
        db.execSQL(
            """
            CREATE TABLE miniTasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                taskId INTEGER,
                miniTaskName TEXT,
                is_done BOOLEAN,
                FOREIGN KEY(taskId) REFERENCES tasks(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        createWhitelistTable(db)
    }

    private fun createWhitelistTable(db: SQLiteDatabase) {
        // Aplikacje, których można używać w trakcie zadania
        db.execSQL("CREATE TABLE IF NOT EXISTS whitelist (packageName TEXT PRIMARY KEY)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS settings")
            db.execSQL("DROP TABLE IF EXISTS miniTasks")
            db.execSQL("DROP TABLE IF EXISTS tasks")
            db.execSQL("DROP TABLE IF EXISTS priority")
            onCreate(db)
            return
        }
        if (oldVersion < 3) {
            // Migracja bez utraty danych użytkownika
            if (!hasColumn(db, "priority", "alarmOn")) {
                db.execSQL("ALTER TABLE priority ADD COLUMN alarmOn BOOLEAN DEFAULT 1")
            }
            if (!hasColumn(db, "priority", "level")) {
                db.execSQL("ALTER TABLE priority ADD COLUMN level INTEGER")
                db.execSQL("UPDATE priority SET level = id")
            }
            if (hasTable(db, "settings")) {
                if (!hasColumn(db, "settings", "permissionsAsked")) {
                    db.execSQL("ALTER TABLE settings ADD COLUMN permissionsAsked BOOLEAN DEFAULT 0")
                }
                insertDefaultSettings(db)
            } else {
                createSettingsTable(db)
            }
            createWhitelistTable(db)
        }
    }

    private fun createSettingsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE settings (
                id INTEGER PRIMARY KEY,
                callendarView INTEGER,
                antyMode BOOLEAN,
                permissionsAsked BOOLEAN DEFAULT 0
            )
            """.trimIndent()
        )
        insertDefaultSettings(db)
    }

    private fun insertDefaultSettings(db: SQLiteDatabase) {
        db.execSQL(
            "INSERT OR IGNORE INTO settings (id, callendarView, antyMode, permissionsAsked) " +
                    "VALUES ($SETTINGS_ROW_ID, 0, 1, 0)"
        )
    }

    private fun hasTable(db: SQLiteDatabase, table: String): Boolean =
        db.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?", arrayOf(table)
        ).use { it.moveToFirst() }

    private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean =
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            val nameIndex = c.getColumnIndexOrThrow("name")
            generateSequence { if (c.moveToNext()) c.getString(nameIndex) else null }.any { it == column }
        }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ---------- ZADANIA ----------

    override fun addTask(task: Task): Long =
        writableDatabase.transaction {
            val taskId = insert("tasks", null, taskValues(task, isDone = false))
            insertMiniTasks(this, taskId, task.miniTasks)
            taskId
        }

    override fun getTasks(): List<Task> {
        val prioritiesById = getPriorities().associateBy { it.id }
        val tasks = mutableListOf<Task>()
        val db = this.readableDatabase

        db.rawQuery("SELECT * FROM tasks", null).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val priorityId = cursor.getInt(cursor.getColumnIndexOrThrow("priority"))
                val priority = prioritiesById[priorityId] ?: continue

                tasks.add(
                    Task(
                        id = id,
                        taskName = cursor.getString(cursor.getColumnIndexOrThrow("taskName")).orEmpty(),
                        description = cursor.getString(cursor.getColumnIndexOrThrow("description")) ?: "",
                        start = LocalDateTime.ofEpochSecond(
                            cursor.getLong(cursor.getColumnIndexOrThrow("start_date")), 0, ZoneOffset.UTC
                        ),
                        end = LocalDateTime.ofEpochSecond(
                            cursor.getLong(cursor.getColumnIndexOrThrow("end_date")), 0, ZoneOffset.UTC
                        ),
                        priority = priority,
                        miniTasks = getMiniTasks(db, id),
                        isDone = cursor.getInt(cursor.getColumnIndexOrThrow("is_done")) == 1
                    )
                )
            }
        }
        return tasks
    }

    private fun getMiniTasks(db: SQLiteDatabase, taskId: Int): List<MiniTask> {
        val result = mutableListOf<MiniTask>()
        db.rawQuery("SELECT * FROM miniTasks WHERE taskId = ?", arrayOf(taskId.toString())).use { c ->
            while (c.moveToNext()) {
                result.add(
                    MiniTask(
                        id = c.getInt(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("miniTaskName")).orEmpty(),
                        done = c.getInt(c.getColumnIndexOrThrow("is_done")) == 1
                    )
                )
            }
        }
        return result
    }

    override fun updateTask(task: Task) {
        writableDatabase.transaction {
            update("tasks", taskValues(task, task.isDone), "id = ?", arrayOf(task.id.toString()))
            delete("miniTasks", "taskId = ?", arrayOf(task.id.toString()))
            insertMiniTasks(this, task.id.toLong(), task.miniTasks)
        }
    }

    override fun deleteTask(taskId: Int) {
        writableDatabase.delete("tasks", "id = ?", arrayOf(taskId.toString()))
    }

    private fun taskValues(task: Task, isDone: Boolean) = ContentValues().apply {
        put("taskName", task.taskName)
        put("description", task.description)
        put("start_date", task.start.toEpochSecond(ZoneOffset.UTC))
        put("end_date", task.end.toEpochSecond(ZoneOffset.UTC))
        put("priority", task.priority.id)
        put("is_done", if (isDone) 1 else 0)
    }

    private fun insertMiniTasks(db: SQLiteDatabase, taskId: Long, miniTasks: List<MiniTask>) {
        for (mini in miniTasks) {
            db.insert("miniTasks", null, ContentValues().apply {
                put("taskId", taskId)
                put("miniTaskName", mini.name)
                put("is_done", if (mini.done) 1 else 0)
            })
        }
    }

    // ---------- PRIORYTETY ----------

    override fun getPriorities(): List<Priority> {
        val priorities = mutableListOf<Priority>()
        readableDatabase.rawQuery("SELECT * FROM priority ORDER BY level, id", null).use { c ->
            while (c.moveToNext()) {
                priorities.add(
                    Priority(
                        id = c.getInt(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("priorityName")).orEmpty(),
                        color = parseColorString(c.getString(c.getColumnIndexOrThrow("color"))),
                        alarmOn = c.getInt(c.getColumnIndexOrThrow("alarmOn")) == 1,
                        level = c.getInt(c.getColumnIndexOrThrow("level"))
                    )
                )
            }
        }
        return priorities
    }

    override fun addPriority(priority: Priority): Long {
        val db = writableDatabase
        val nextLevel = db.rawQuery("SELECT COALESCE(MAX(level), 0) + 1 FROM priority", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 1
        }
        return db.insert("priority", null, priorityValues(priority).apply { put("level", nextLevel) })
    }

    override fun updatePriority(priority: Priority) {
        writableDatabase.update(
            "priority", priorityValues(priority), "id = ?", arrayOf(priority.id.toString())
        )
    }

    private fun priorityValues(priority: Priority) = ContentValues().apply {
        put("priorityName", priority.name)
        put("color", priority.color.toColorString())
        put("alarmOn", if (priority.alarmOn) 1 else 0)
    }

    // Zapisuje kolejność ważności: pierwszy na liście = najważniejszy.
    override fun reorderPriorities(orderedIds: List<Int>) {
        writableDatabase.transaction {
            orderedIds.forEachIndexed { index, id ->
                update(
                    "priority",
                    ContentValues().apply { put("level", index + 1) },
                    "id = ?",
                    arrayOf(id.toString())
                )
            }
        }
    }

    override fun countTasksWithPriority(priorityId: Int): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM tasks WHERE priority = ?", arrayOf(priorityId.toString())
        ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    override fun deletePriority(priorityId: Int) {
        writableDatabase.delete("priority", "id = ?", arrayOf(priorityId.toString()))
    }

    // ---------- WHITELISTA APLIKACJI ----------

    override fun getWhitelist(): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.rawQuery("SELECT packageName FROM whitelist", null).use { c ->
            while (c.moveToNext()) result.add(c.getString(0))
        }
        return result
    }

    override fun setWhitelisted(packageName: String, allowed: Boolean) {
        val db = writableDatabase
        if (allowed) {
            db.insertWithOnConflict(
                "whitelist",
                null,
                ContentValues().apply { put("packageName", packageName) },
                SQLiteDatabase.CONFLICT_IGNORE
            )
        } else {
            db.delete("whitelist", "packageName = ?", arrayOf(packageName))
        }
    }

    // ---------- USTAWIENIA ----------

    override fun getCalendarView(): CalendarViewMode =
        readableDatabase.rawQuery(
            "SELECT callendarView FROM settings WHERE id = $SETTINGS_ROW_ID", null
        ).use { c -> CalendarViewMode.fromOrdinal(if (c.moveToFirst()) c.getInt(0) else 0) }

    override fun setCalendarView(mode: CalendarViewMode) {
        updateSettings(ContentValues().apply { put("callendarView", mode.ordinal) })
    }

    override fun wasPermissionsPromptShown(): Boolean =
        readableDatabase.rawQuery(
            "SELECT permissionsAsked FROM settings WHERE id = $SETTINGS_ROW_ID", null
        ).use { c -> c.moveToFirst() && c.getInt(0) == 1 }

    override fun markPermissionsPromptShown() {
        updateSettings(ContentValues().apply { put("permissionsAsked", 1) })
    }

    private fun updateSettings(values: ContentValues) {
        writableDatabase.update("settings", values, "id = ?", arrayOf(SETTINGS_ROW_ID.toString()))
    }
}
