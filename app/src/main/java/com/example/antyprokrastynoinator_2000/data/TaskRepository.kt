package com.example.antyprokrastynoinator_2000.data

import com.example.antyprokrastynoinator_2000.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime

object TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _whitelistedPackages = MutableStateFlow<Set<String>>(emptySet())
    val whitelistedPackages: StateFlow<Set<String>> = _whitelistedPackages.asStateFlow()

    fun refresh(source: TaskDataSource) {
        refreshTasks(source)
        refreshWhitelist(source)
    }

    fun refreshTasks(source: TaskDataSource) {
        _tasks.value = source.getTasks()
    }

    fun refreshWhitelist(source: TaskDataSource) {
        _whitelistedPackages.value = source.getWhitelist()
    }

    fun activeTask(now: LocalDateTime = LocalDateTime.now()): Task? =
        _tasks.value
            .filter { it.priority.alarmOn && !now.isBefore(it.start) && now.isBefore(it.end) }
            .minByOrNull { it.priority.level }

    fun hasUpcomingOrActiveTask(now: LocalDateTime = LocalDateTime.now()): Boolean =
        _tasks.value.any { it.priority.alarmOn && it.end.isAfter(now) }
}
