package com.example.antyprokrastynoinator_2000.utils

import com.example.antyprokrastynoinator_2000.at
import com.example.antyprokrastynoinator_2000.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TimeUtilsTest {

    private val dec5: LocalDate = LocalDate.of(2026, 12, 5)
    private val dec6: LocalDate = LocalDate.of(2026, 12, 6)

    @Test
    fun shouldOccurOnDayWhenTaskIsWithinThatDay() {
        // given
        val t = task(start = at(5, 10), end = at(5, 12))

        // when
        val result = t.occursOn(dec5)

        // then
        assertTrue(result)
    }

    @Test
    fun shouldNotOccurOnDayWhenTaskIsOnAnotherDay() {
        // given
        val t = task(start = at(5, 10), end = at(5, 12))

        // when
        val result = t.occursOn(dec6)

        // then
        assertFalse(result)
    }

    @Test
    fun shouldOccurOnBothDaysWhenTaskSpansMidnight() {
        // given
        val t = task(start = at(5, 22), end = at(6, 2))

        // when
        val onFirst = t.occursOn(dec5)
        val onSecond = t.occursOn(dec6)

        // then
        assertTrue(onFirst)
        assertTrue(onSecond)
    }

    @Test
    fun shouldNotOccurOnNextDayWhenTaskEndsExactlyAtMidnight() {
        // given
        val t = task(start = at(5, 22), end = at(6, 0))

        // when
        val result = t.occursOn(dec6)

        // then
        assertFalse(result)
    }

    @Test
    fun shouldReturnMinutesSinceMidnightWhenTaskStartsOnGivenDay() {
        // given
        val t = task(start = at(5, 10, 30), end = at(5, 12))

        // when
        val result = t.startMinuteOn(dec5)

        // then
        assertEquals(630, result)
    }

    @Test
    fun shouldReturnZeroStartMinuteWhenTaskStartedDayBefore() {
        // given
        val t = task(start = at(5, 22), end = at(6, 2))

        // when
        val result = t.startMinuteOn(dec6)

        // then
        assertEquals(0, result)
    }

    @Test
    fun shouldReturnMinutesSinceMidnightWhenTaskEndsOnGivenDay() {
        // given
        val t = task(start = at(5, 10), end = at(5, 12, 15))

        // when
        val result = t.endMinuteOn(dec5)

        // then
        assertEquals(735, result)
    }

    @Test
    fun shouldReturnEndOfDayWhenTaskEndsNextDay() {
        // given
        val t = task(start = at(5, 22), end = at(6, 2))

        // when
        val result = t.endMinuteOn(dec5)

        // then
        assertEquals(1440, result)
    }

    @Test
    fun shouldFormatAsDayMonthYearHourMinuteWhenFormattingForTask() {
        // given
        val dateTime = at(5, 9, 5)

        // when
        val result = dateTime.formatForTask()

        // then
        assertEquals("05.12.2026 09:05", result)
    }
}
