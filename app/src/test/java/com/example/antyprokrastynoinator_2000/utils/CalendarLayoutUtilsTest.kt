package com.example.antyprokrastynoinator_2000.utils

import com.example.antyprokrastynoinator_2000.at
import com.example.antyprokrastynoinator_2000.model.PlacedTask
import com.example.antyprokrastynoinator_2000.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarLayoutUtilsTest {

    private fun placed(id: Int, startMin: Int, durationMin: Int) = PlacedTask(
        task = task(id = id, start = at(5, 0), end = at(5, 1)),
        startMin = startMin,
        durationMin = durationMin
    )

    @Test
    fun shouldReturnEmptyListWhenThereAreNoTasks() {
        // when
        val result = assignTaskColumns(emptyList())

        // then
        assertTrue(result.isEmpty())
    }

    @Test
    fun shouldUseSingleColumnWhenTasksDoNotOverlap() {
        // given
        val tasks = listOf(placed(1, 60, 60), placed(2, 180, 30))

        // when
        val result = assignTaskColumns(tasks)

        // then
        assertEquals(listOf(0, 0), result.map { it.column })
        assertEquals(listOf(1, 1), result.map { it.totalColumns })
    }

    @Test
    fun shouldUseSingleColumnWhenTaskStartsExactlyWhenPreviousEnds() {
        // given
        val tasks = listOf(placed(1, 60, 60), placed(2, 120, 60))

        // when
        val result = assignTaskColumns(tasks)

        // then
        assertEquals(listOf(1, 1), result.map { it.totalColumns })
    }

    @Test
    fun shouldSplitIntoTwoColumnsWhenTwoTasksOverlap() {
        // given
        val tasks = listOf(placed(1, 60, 120), placed(2, 90, 60))

        // when
        val result = assignTaskColumns(tasks)

        // then
        assertEquals(listOf(0, 1), result.map { it.column })
        assertEquals(listOf(2, 2), result.map { it.totalColumns })
    }

    @Test
    fun shouldReuseFreedColumnWhenClusterHasThreeTasks() {
        // given
        val tasks = listOf(placed(1, 0, 240), placed(2, 30, 60), placed(3, 120, 60))

        // when
        val result = assignTaskColumns(tasks)

        // then
        assertEquals(listOf(0, 1, 1), result.map { it.column })
        assertEquals(listOf(2, 2, 2), result.map { it.totalColumns })
    }

    @Test
    fun shouldComputeColumnsSeparatelyForEachCluster() {
        // given
        val tasks = listOf(placed(1, 0, 60), placed(2, 30, 60), placed(3, 300, 60))

        // when
        val result = assignTaskColumns(tasks)

        // then
        assertEquals(listOf(2, 2, 1), result.map { it.totalColumns })
        assertEquals(0, result.last().column)
    }
}
