package com.example.antyprokrastynoinator_2000

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.MiniTask
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.utils.parseColorString
import com.example.antyprokrastynoinator_2000.utils.toColorString
import java.time.LocalDateTime
import java.time.ZoneOffset

class Database(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "prokrastynoinator.db"
        private const val DATABASE_VERSION = 3
        private const val SETTINGS_ROW_ID = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabela Ustawień widoku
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
        db.execSQL("INSERT INTO settings (id, callendarView, antyMode, permissionsAsked) VALUES ($SETTINGS_ROW_ID, 0, 1, 0)")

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
        db.execSQL(
            """
            INSERT INTO priority (priorityName, color, alarmOn, level) VALUES
            ('bardzo ważne', '0xFF8B1E3F', 1, 1),
            ('ważne', '0xFF1E4E79', 1, 2),
            ('mało ważne', '0xFF2E6F95', 0, 3);
            """.trimIndent()
        )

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
            db.execSQL("ALTER TABLE priority ADD COLUMN level INTEGER")
            db.execSQL("UPDATE priority SET level = id")
            db.execSQL("ALTER TABLE settings ADD COLUMN permissionsAsked BOOLEAN DEFAULT 0")
            db.execSQL(
                "INSERT OR IGNORE INTO settings (id, callendarView, antyMode, permissionsAsked) " +
                        "VALUES ($SETTINGS_ROW_ID, 0, 1, 0)"
            )
            createWhitelistTable(db)
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ---------- ZADANIA ----------

    fun addTask(task: Task): Long {
        val db = this.writableDatabase
        var taskId: Long = -1

        db.beginTransaction()
        try {
            taskId = db.insert("tasks", null, taskValues(task, isDone = false))
            insertMiniTasks(db, taskId, task.miniTasks)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return taskId
    }

    fun getTasks(): List<Task> {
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
                        taskName = cursor.getString(cursor.getColumnIndexOrThrow("taskName")),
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
                        name = c.getString(c.getColumnIndexOrThrow("miniTaskName")),
                        done = c.getInt(c.getColumnIndexOrThrow("is_done")) == 1
                    )
                )
            }
        }
        return result
    }

    fun updateTask(task: Task) {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            db.update("tasks", taskValues(task, task.isDone), "id = ?", arrayOf(task.id.toString()))
            db.delete("miniTasks", "taskId = ?", arrayOf(task.id.toString()))
            insertMiniTasks(db, task.id.toLong(), task.miniTasks)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteTask(taskId: Int) {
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

    fun getPriorities(): List<Priority> {
        val priorities = mutableListOf<Priority>()
        readableDatabase.rawQuery("SELECT * FROM priority ORDER BY level, id", null).use { c ->
            while (c.moveToNext()) {
                priorities.add(
                    Priority(
                        id = c.getInt(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("priorityName")),
                        color = parseColorString(c.getString(c.getColumnIndexOrThrow("color"))),
                        alarmOn = c.getInt(c.getColumnIndexOrThrow("alarmOn")) == 1,
                        level = c.getInt(c.getColumnIndexOrThrow("level"))
                    )
                )
            }
        }
        return priorities
    }

    fun addPriority(priority: Priority): Long {
        val db = writableDatabase
        val nextLevel = db.rawQuery("SELECT COALESCE(MAX(level), 0) + 1 FROM priority", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 1
        }
        return db.insert("priority", null, priorityValues(priority).apply { put("level", nextLevel) })
    }

    fun updatePriority(priority: Priority) {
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
    fun reorderPriorities(orderedIds: List<Int>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            orderedIds.forEachIndexed { index, id ->
                db.update(
                    "priority",
                    ContentValues().apply { put("level", index + 1) },
                    "id = ?",
                    arrayOf(id.toString())
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun countTasksWithPriority(priorityId: Int): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM tasks WHERE priority = ?", arrayOf(priorityId.toString())
        ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    fun deletePriority(priorityId: Int) {
        writableDatabase.delete("priority", "id = ?", arrayOf(priorityId.toString()))
    }

    // ---------- WHITELISTA APLIKACJI ----------

    fun getWhitelist(): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.rawQuery("SELECT packageName FROM whitelist", null).use { c ->
            while (c.moveToNext()) result.add(c.getString(0))
        }
        return result
    }

    fun setWhitelisted(packageName: String, allowed: Boolean) {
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

    fun getCalendarView(): CalendarViewMode =
        readableDatabase.rawQuery(
            "SELECT callendarView FROM settings WHERE id = $SETTINGS_ROW_ID", null
        ).use { c -> CalendarViewMode.fromOrdinal(if (c.moveToFirst()) c.getInt(0) else 0) }

    fun setCalendarView(mode: CalendarViewMode) {
        updateSettings(ContentValues().apply { put("callendarView", mode.ordinal) })
    }

    fun wasPermissionsPromptShown(): Boolean =
        readableDatabase.rawQuery(
            "SELECT permissionsAsked FROM settings WHERE id = $SETTINGS_ROW_ID", null
        ).use { c -> c.moveToFirst() && c.getInt(0) == 1 }

    fun markPermissionsPromptShown() {
        updateSettings(ContentValues().apply { put("permissionsAsked", 1) })
    }

    private fun updateSettings(values: ContentValues) {
        writableDatabase.update("settings", values, "id = ?", arrayOf(SETTINGS_ROW_ID.toString()))
    }
}
