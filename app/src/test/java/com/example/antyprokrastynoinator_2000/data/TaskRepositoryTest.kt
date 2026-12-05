package com.example.antyprokrastynoinator_2000.data

import com.example.antyprokrastynoinator_2000.FakeTaskDataSource
import com.example.antyprokrastynoinator_2000.HIGH_PRIORITY
import com.example.antyprokrastynoinator_2000.LOW_PRIORITY
import com.example.antyprokrastynoinator_2000.at
import com.example.antyprokrastynoinator_2000.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TaskRepositoryTest {

    @Before
    fun resetRepository() {
        TaskRepository.refresh(FakeTaskDataSource())
    }

    @Test
    fun shouldExposeTasksFromSourceWhenRefreshed() {
        // given
        val stored = task(id = 1, start = at(5, 10), end = at(5, 12))
        val source = FakeTaskDataSource(listOf(stored))

        // when
        TaskRepository.refresh(source)

        // then
        assertEquals(listOf(stored), TaskRepository.tasks.value)
    }

    @Test
    fun shouldSeeChangesMadeInSourceAfterRefresh() {
        // given
        val source = FakeTaskDataSource()
        TaskRepository.refresh(source)
        val added = task(id = 1, start = at(5, 10), end = at(5, 12))

        // when
        source.addTask(added)
        TaskRepository.refresh(source)

        // then
        assertEquals(listOf(added), TaskRepository.tasks.value)
    }

    @Test
    fun shouldReturnActiveTaskWhenNowIsWithinTask() {
        // given
        val active = task(id = 1, start = at(5, 10), end = at(5, 12))
        TaskRepository.refresh(FakeTaskDataSource(listOf(active)))

        // when
        val result = TaskRepository.activeTask(now = at(5, 11))

        // then
        assertEquals(active, result)
    }

    @Test
    fun shouldReturnActiveTaskWhenNowEqualsTaskStart() {
        // given
        val active = task(id = 1, start = at(5, 10), end = at(5, 12))
        TaskRepository.refresh(FakeTaskDataSource(listOf(active)))

        // when
        val result = TaskRepository.activeTask(now = at(5, 10))

        // then
        assertEquals(active, result)
    }

    @Test
    fun shouldReturnNoActiveTaskWhenNowEqualsTaskEnd() {
        // given
        val finished = task(id = 1, start = at(5, 10), end = at(5, 12))
        TaskRepository.refresh(FakeTaskDataSource(listOf(finished)))

        // when
        val result = TaskRepository.activeTask(now = at(5, 12))

        // then
        assertNull(result)
    }

    @Test
    fun shouldReturnHigherPriorityTaskWhenActiveTasksOverlap() {
        // given
        val low = task(id = 1, start = at(5, 10), end = at(5, 12), priority = LOW_PRIORITY)
        val high = task(id = 2, start = at(5, 11), end = at(5, 13), priority = HIGH_PRIORITY)
        TaskRepository.refresh(FakeTaskDataSource(listOf(low, high)))

        // when
        val result = TaskRepository.activeTask(now = at(5, 11, 30))

        // then
        assertEquals(high, result)
    }

    @Test
    fun shouldReportUpcomingTaskWhenTaskEndsInFuture() {
        // given
        val upcoming = task(id = 1, start = at(6, 10), end = at(6, 12))
        TaskRepository.refresh(FakeTaskDataSource(listOf(upcoming)))

        // when
        val result = TaskRepository.hasUpcomingOrActiveTask(now = at(5, 10))

        // then
        assertTrue(result)
    }

    @Test
    fun shouldReportNoUpcomingTaskWhenAllTasksEnded() {
        // given
        val past = task(id = 1, start = at(5, 10), end = at(5, 12))
        TaskRepository.refresh(FakeTaskDataSource(listOf(past)))

        // when
        val result = TaskRepository.hasUpcomingOrActiveTask(now = at(5, 13))

        // then
        assertFalse(result)
    }
}
