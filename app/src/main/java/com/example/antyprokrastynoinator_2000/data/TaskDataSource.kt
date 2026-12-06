package com.example.antyprokrastynoinator_2000.data

import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task

interface TaskDataSource {
    fun getTasks(): List<Task>
    fun addTask(task: Task): Long
    fun updateTask(task: Task)
    fun deleteTask(taskId: Int)

    fun getPriorities(): List<Priority>
    fun addPriority(priority: Priority): Long
    fun updatePriority(priority: Priority)
    fun reorderPriorities(orderedIds: List<Int>)
    fun countTasksWithPriority(priorityId: Int): Int
    fun deletePriority(priorityId: Int)

    fun getWhitelist(): Set<String>
    fun setWhitelisted(packageName: String, allowed: Boolean)

    fun getCalendarView(): CalendarViewMode
    fun setCalendarView(mode: CalendarViewMode)
    fun wasPermissionsPromptShown(): Boolean
    fun markPermissionsPromptShown()
}
