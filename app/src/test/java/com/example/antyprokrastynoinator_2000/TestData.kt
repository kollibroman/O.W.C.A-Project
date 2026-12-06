package com.example.antyprokrastynoinator_2000

import androidx.compose.ui.graphics.Color
import com.example.antyprokrastynoinator_2000.data.TaskDataSource
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task
import java.time.LocalDateTime

val HIGH_PRIORITY = Priority(id = 1, name = "High", color = Color(0xFFFF0000))
val LOW_PRIORITY = Priority(id = 2, name = "Low", color = Color(0xFF00FF00))

fun task(
    id: Int = 1,
    start: LocalDateTime,
    end: LocalDateTime,
    priority: Priority = HIGH_PRIORITY,
) = Task(
    id = id,
    taskName = "Task $id",
    description = "",
    miniTasks = emptyList(),
    start = start,
    end = end,
    priority = priority,
)

fun at(day: Int, hour: Int, minute: Int = 0): LocalDateTime =
    LocalDateTime.of(2026, 12, day, hour, minute)

class FakeTaskDataSource(
    initialTasks: List<Task> = emptyList(),
    initialPriorities: List<Priority> = listOf(HIGH_PRIORITY, LOW_PRIORITY),
) : TaskDataSource {
    val storedTasks = initialTasks.toMutableList()
    val storedPriorities = initialPriorities.toMutableList()
    val storedWhitelist = mutableSetOf<String>()
    var storedCalendarView = CalendarViewMode.DAY
    var permissionsPromptShown = false

    override fun getTasks(): List<Task> = storedTasks.toList()
    override fun addTask(task: Task): Long {
        storedTasks.add(task)
        return task.id.toLong()
    }
    override fun updateTask(task: Task) {
        storedTasks.replaceAll { if (it.id == task.id) task else it }
    }
    override fun deleteTask(taskId: Int) {
        storedTasks.removeAll { it.id == taskId }
    }

    override fun getPriorities(): List<Priority> = storedPriorities.sortedBy { it.level }
    override fun addPriority(priority: Priority): Long {
        val id = (storedPriorities.maxOfOrNull { it.id } ?: 0) + 1
        val level = (storedPriorities.maxOfOrNull { it.level } ?: 0) + 1
        storedPriorities.add(priority.copy(id = id, level = level))
        return id.toLong()
    }
    override fun updatePriority(priority: Priority) {
        storedPriorities.replaceAll { if (it.id == priority.id) priority.copy(level = it.level) else it }
    }
    override fun reorderPriorities(orderedIds: List<Int>) {
        storedPriorities.replaceAll { it.copy(level = orderedIds.indexOf(it.id) + 1) }
    }
    override fun countTasksWithPriority(priorityId: Int): Int =
        storedTasks.count { it.priority.id == priorityId }
    override fun deletePriority(priorityId: Int) {
        storedPriorities.removeAll { it.id == priorityId }
    }

    override fun getWhitelist(): Set<String> = storedWhitelist.toSet()
    override fun setWhitelisted(packageName: String, allowed: Boolean) {
        if (allowed) storedWhitelist.add(packageName) else storedWhitelist.remove(packageName)
    }

    override fun getCalendarView(): CalendarViewMode = storedCalendarView
    override fun setCalendarView(mode: CalendarViewMode) {
        storedCalendarView = mode
    }
    override fun wasPermissionsPromptShown(): Boolean = permissionsPromptShown
    override fun markPermissionsPromptShown() {
        permissionsPromptShown = true
    }
}
