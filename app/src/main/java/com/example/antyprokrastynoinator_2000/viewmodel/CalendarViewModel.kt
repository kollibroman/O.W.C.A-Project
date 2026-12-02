package com.example.antyprokrastynoinator_2000.viewmodel

import androidx.lifecycle.ViewModel
import com.example.antyprokrastynoinator_2000.Database
import com.example.antyprokrastynoinator_2000.data.TaskRepository
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface PriorityDeleteResult {
    data object Deleted : PriorityDeleteResult
    data class InUse(val taskCount: Int) : PriorityDeleteResult
    data object LastPriority : PriorityDeleteResult
}

class CalendarViewModel(private val database: Database) : ViewModel() {

    private val _taskList: MutableStateFlow<List<Task>> = TaskRepository.tasks
    val taskList: StateFlow<List<Task>> = _taskList.asStateFlow()

    private val _priorityList = MutableStateFlow<List<Priority>>(emptyList())
    val priorityList: StateFlow<List<Priority>> = _priorityList.asStateFlow()

    val whitelist: StateFlow<Set<String>> = TaskRepository.whitelistedPackages.asStateFlow()

    private val _viewMode = MutableStateFlow(CalendarViewMode.DAY)
    val viewMode: StateFlow<CalendarViewMode> = _viewMode.asStateFlow()

    init {
        loadPriorities()
        loadTasks()
        TaskRepository.whitelistedPackages.value = database.getWhitelist()
        _viewMode.value = database.getCalendarView()
    }

    private fun loadTasks() {
        _taskList.value = database.getTasks()
    }

    private fun loadPriorities() {
        _priorityList.value = database.getPriorities()
    }

    // Sprawdza, czy zadanie koliduje z innym zadaniem o wyższym lub równym priorytecie.
    private fun hasCollision(task: Task): Boolean {
        val newLevel = currentLevel(task.priority)
        return _taskList.value.any { existingTask ->
            val overlaps =
                task.id != existingTask.id &&
                        task.start.isBefore(existingTask.end) &&
                        existingTask.start.isBefore(task.end)

            overlaps && newLevel >= currentLevel(existingTask.priority)
        }
    }

    private fun currentLevel(priority: Priority): Int =
        _priorityList.value.firstOrNull { it.id == priority.id }?.level ?: priority.level

    // ---------- ZADANIA ----------

    fun addTask(newTask: Task): Boolean {
        if (hasCollision(newTask)) return false
        database.addTask(newTask)
        loadTasks()
        return true
    }

    fun updateTask(updatedTask: Task): Boolean {
        val taskExists = _taskList.value.any { it.id == updatedTask.id }
        if (!taskExists || hasCollision(updatedTask)) return false
        database.updateTask(updatedTask)
        loadTasks()
        return true
    }

    fun deleteTask(taskId: Int) {
        database.deleteTask(taskId)
        loadTasks()
    }

    // ---------- PRIORYTETY ----------

    fun addPriority(priority: Priority) {
        database.addPriority(priority)
        loadPriorities()
    }

    fun updatePriority(priority: Priority) {
        database.updatePriority(priority)
        loadPriorities()
        loadTasks() // zadania przechowują kopię priorytetu (kolor, nazwa)
    }

    // direction: -1 = wyżej (ważniejszy), +1 = niżej
    fun movePriority(priorityId: Int, direction: Int) {
        val ordered = _priorityList.value.map { it.id }.toMutableList()
        val from = ordered.indexOf(priorityId)
        val to = from + direction
        if (from == -1 || to !in ordered.indices) return
        ordered.add(to, ordered.removeAt(from))
        database.reorderPriorities(ordered)
        loadPriorities()
        loadTasks()
    }

    fun deletePriority(priorityId: Int): PriorityDeleteResult {
        if (_priorityList.value.size <= 1) return PriorityDeleteResult.LastPriority
        val inUse = database.countTasksWithPriority(priorityId)
        if (inUse > 0) return PriorityDeleteResult.InUse(inUse)
        database.deletePriority(priorityId)
        loadPriorities()
        return PriorityDeleteResult.Deleted
    }

    // ---------- WHITELISTA ----------

    fun setWhitelisted(packageName: String, allowed: Boolean) {
        database.setWhitelisted(packageName, allowed)
        TaskRepository.whitelistedPackages.value = database.getWhitelist()
    }

    // ---------- USTAWIENIA ----------

    fun setViewMode(mode: CalendarViewMode) {
        _viewMode.value = mode
        database.setCalendarView(mode)
    }

    fun shouldAskForPermissions(): Boolean = !database.wasPermissionsPromptShown()

    fun markPermissionsAsked() = database.markPermissionsPromptShown()
}
