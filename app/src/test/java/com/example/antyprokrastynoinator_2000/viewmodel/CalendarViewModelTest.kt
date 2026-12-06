package com.example.antyprokrastynoinator_2000.viewmodel

import com.example.antyprokrastynoinator_2000.FakeTaskDataSource
import com.example.antyprokrastynoinator_2000.HIGH_PRIORITY
import com.example.antyprokrastynoinator_2000.LOW_PRIORITY
import com.example.antyprokrastynoinator_2000.at
import com.example.antyprokrastynoinator_2000.data.TaskRepository
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalendarViewModelTest {

    @Before
    fun resetRepository() {
        TaskRepository.refresh(FakeTaskDataSource())
    }

    @Test
    fun shouldLoadTasksAndPrioritiesWhenCreated() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12))
        val db = FakeTaskDataSource(listOf(existing))

        // when
        val vm = CalendarViewModel(db)

        // then
        assertEquals(listOf(existing), vm.taskList.value)
        assertEquals(listOf(HIGH_PRIORITY, LOW_PRIORITY), vm.priorityList.value)
    }

    @Test
    fun shouldAddTaskWhenCalendarIsEmpty() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())
        val newTask = task(id = 1, start = at(5, 10), end = at(5, 12))

        // when
        val result = vm.addTask(newTask)

        // then
        assertTrue(result)
        assertEquals(listOf(newTask), vm.taskList.value)
    }

    @Test
    fun shouldRejectTaskWhenItOverlapsTaskWithSamePriority() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12), priority = HIGH_PRIORITY)
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))
        val newTask = task(id = 2, start = at(5, 11), end = at(5, 13), priority = HIGH_PRIORITY)

        // when
        val result = vm.addTask(newTask)

        // then
        assertFalse(result)
        assertEquals(listOf(existing), vm.taskList.value)
    }

    @Test
    fun shouldRejectTaskWhenItOverlapsTaskWithHigherPriority() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12), priority = HIGH_PRIORITY)
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))
        val newTask = task(id = 2, start = at(5, 11), end = at(5, 13), priority = LOW_PRIORITY)

        // when
        val result = vm.addTask(newTask)

        // then
        assertFalse(result)
    }

    @Test
    fun shouldAddTaskWhenItOverlapsTaskWithLowerPriority() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12), priority = LOW_PRIORITY)
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))
        val newTask = task(id = 2, start = at(5, 11), end = at(5, 13), priority = HIGH_PRIORITY)

        // when
        val result = vm.addTask(newTask)

        // then
        assertTrue(result)
        assertEquals(2, vm.taskList.value.size)
    }

    @Test
    fun shouldAddTaskWhenItStartsExactlyWhenAnotherEnds() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12))
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))
        val newTask = task(id = 2, start = at(5, 12), end = at(5, 13))

        // when
        val result = vm.addTask(newTask)

        // then
        assertTrue(result)
    }

    @Test
    fun shouldNotUpdateTaskWhenIdDoesNotExist() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())
        val missing = task(id = 99, start = at(5, 10), end = at(5, 12))

        // when
        val result = vm.updateTask(missing)

        // then
        assertFalse(result)
        assertTrue(vm.taskList.value.isEmpty())
    }

    @Test
    fun shouldUpdateTaskWhenItOverlapsOnlyItsOwnOldTime() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12))
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))
        val moved = existing.copy(start = at(5, 11), end = at(5, 13))

        // when
        val result = vm.updateTask(moved)

        // then
        assertTrue(result)
        assertEquals(listOf(moved), vm.taskList.value)
    }

    @Test
    fun shouldNotUpdateTaskWhenMovedOntoAnotherTaskWithSamePriority() {
        // given
        val first = task(id = 1, start = at(5, 10), end = at(5, 12))
        val second = task(id = 2, start = at(5, 14), end = at(5, 15))
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(first, second)))
        val moved = second.copy(start = at(5, 11), end = at(5, 13))

        // when
        val result = vm.updateTask(moved)

        // then
        assertFalse(result)
        assertEquals(listOf(first, second), vm.taskList.value)
    }

    @Test
    fun shouldRemoveTaskFromListWhenDeleted() {
        // given
        val first = task(id = 1, start = at(5, 10), end = at(5, 12))
        val second = task(id = 2, start = at(5, 14), end = at(5, 15))
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(first, second)))

        // when
        vm.deleteTask(1)

        // then
        assertEquals(listOf(second), vm.taskList.value)
    }

    @Test
    fun shouldUpdateSharedRepositoryWhenTaskIsAdded() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())
        val newTask = task(id = 1, start = at(5, 10), end = at(5, 12))

        // when
        vm.addTask(newTask)

        // then
        assertEquals(listOf(newTask), TaskRepository.tasks.value)
    }

    @Test
    fun shouldMakePriorityMoreImportantWhenMovedUp() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())

        // when
        vm.movePriority(LOW_PRIORITY.id, -1)

        // then
        assertEquals(listOf(LOW_PRIORITY.id, HIGH_PRIORITY.id), vm.priorityList.value.map { it.id })
    }

    @Test
    fun shouldRefuseToDeletePriorityWhenTasksUseIt() {
        // given
        val existing = task(id = 1, start = at(5, 10), end = at(5, 12), priority = LOW_PRIORITY)
        val vm = CalendarViewModel(FakeTaskDataSource(listOf(existing)))

        // when
        val result = vm.deletePriority(LOW_PRIORITY.id)

        // then
        assertEquals(PriorityDeleteResult.InUse(1), result)
        assertEquals(2, vm.priorityList.value.size)
    }

    @Test
    fun shouldRefuseToDeleteLastPriority() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource(initialPriorities = listOf(HIGH_PRIORITY)))

        // when
        val result = vm.deletePriority(HIGH_PRIORITY.id)

        // then
        assertEquals(PriorityDeleteResult.LastPriority, result)
    }

    @Test
    fun shouldDeleteUnusedPriority() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())

        // when
        val result = vm.deletePriority(LOW_PRIORITY.id)

        // then
        assertEquals(PriorityDeleteResult.Deleted, result)
        assertEquals(listOf(HIGH_PRIORITY.id), vm.priorityList.value.map { it.id })
    }

    @Test
    fun shouldUpdateSharedWhitelistWhenAppIsAllowed() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())

        // when
        vm.setWhitelisted("com.example.notes", allowed = true)

        // then
        assertEquals(setOf("com.example.notes"), TaskRepository.whitelistedPackages.value)
    }

    @Test
    fun shouldPersistViewModeWhenChanged() {
        // given
        val source = FakeTaskDataSource()
        val vm = CalendarViewModel(source)

        // when
        vm.setViewMode(CalendarViewMode.MONTH)

        // then
        assertEquals(CalendarViewMode.MONTH, vm.viewMode.value)
        assertEquals(CalendarViewMode.MONTH, source.storedCalendarView)
    }

    @Test
    fun shouldAskForPermissionsOnlyUntilMarked() {
        // given
        val vm = CalendarViewModel(FakeTaskDataSource())

        // when
        val before = vm.shouldAskForPermissions()
        vm.markPermissionsAsked()
        val after = vm.shouldAskForPermissions()

        // then
        assertTrue(before)
        assertFalse(after)
    }
}
