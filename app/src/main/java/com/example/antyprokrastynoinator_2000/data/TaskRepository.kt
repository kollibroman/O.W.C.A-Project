package com.example.antyprokrastynoinator_2000.data

import com.example.antyprokrastynoinator_2000.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDateTime

object TaskRepository {
    val tasks = MutableStateFlow<List<Task>>(emptyList())

    val whitelistedPackages = MutableStateFlow<Set<String>>(emptySet())

    fun activeTask(now: LocalDateTime = LocalDateTime.now()): Task? =
        tasks.value
            .filter { it.priority.alarmOn && !now.isBefore(it.start) && now.isBefore(it.end) }
            .minByOrNull { it.priority.level }

    fun hasUpcomingOrActiveTask(now: LocalDateTime = LocalDateTime.now()): Boolean =
        tasks.value.any { it.priority.alarmOn && it.end.isAfter(now) }
}
