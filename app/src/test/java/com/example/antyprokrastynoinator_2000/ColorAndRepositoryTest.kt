package com.example.antyprokrastynoinator_2000

import androidx.compose.ui.graphics.Color
import com.example.antyprokrastynoinator_2000.data.TaskDataSource
import com.example.antyprokrastynoinator_2000.data.TaskRepository
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.ui.theme.PriorityPalette
import com.example.antyprokrastynoinator_2000.utils.parseColorString
import com.example.antyprokrastynoinator_2000.utils.readableContentColor
import com.example.antyprokrastynoinator_2000.utils.toColorString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ColorAndRepositoryTest {

    @Test
    fun parsesStoredColorFormats() {
        assertEquals(Color(0xFF8B1E3F), parseColorString("0xFF8B1E3F"))
        // Bez kanału alfa kolor ma być nieprzezroczysty, a nie niewidoczny.
        assertEquals(Color(0xFF8B1E3F), parseColorString("#8B1E3F"))
        assertEquals(Color(0xFF8B1E3F), parseColorString("8b1e3f"))
        assertEquals(1f, parseColorString("garbage").alpha)
    }

    @Test
    fun colorRoundTrip() {
        PriorityPalette.forEach { assertEquals(it, parseColorString(it.toColorString())) }
        assertEquals("0xFF8B1E3F", Color(0xFF8B1E3F).toColorString())
    }

    @Test
    fun everyPaletteColorHasReadableText() {
        PriorityPalette.forEach { bg ->
            val ratio = contrast(bg, readableContentColor(bg))
            assertTrue("Kontrast dla ${bg.toColorString()} = $ratio", ratio >= 4.5)
        }
        assertEquals(Color.White, readableContentColor(Color(0xFF8B1E3F)))
        assertEquals(NavyPrimary, readableContentColor(Color(0xFFF2C14E)))
    }

    @Test
    fun activeTaskRespectsAlarmAndPriorityLevel() {
        val now = LocalDateTime.of(2026, 12, 2, 10, 0)
        val important = Priority(1, "bardzo ważne", Color.Red, alarmOn = true, level = 1)
        val normal = Priority(2, "ważne", Color.Blue, alarmOn = true, level = 2)
        val noAlarm = Priority(3, "mało ważne", Color.Gray, alarmOn = false, level = 3)
        fun task(id: Int, p: Priority) =
            Task(id, "t$id", "", emptyList(), now.minusHours(1), now.plusHours(1), p)

        TaskRepository.refreshTasks(FakeSource(listOf(task(1, noAlarm))))
        assertNull(TaskRepository.activeTask(now))

        TaskRepository.refreshTasks(FakeSource(listOf(task(1, normal), task(2, important))))
        assertEquals(2, TaskRepository.activeTask(now)?.id)
    }

    private class FakeSource(private val tasks: List<Task>) : TaskDataSource {
        override fun getTasks() = tasks
        override fun addTask(task: Task): Long = error("unused")
        override fun updateTask(task: Task) = error("unused")
        override fun deleteTask(taskId: Int) = error("unused")
        override fun getPriorities(): List<Priority> = emptyList()
        override fun addPriority(priority: Priority): Long = error("unused")
        override fun updatePriority(priority: Priority) = error("unused")
        override fun reorderPriorities(orderedIds: List<Int>) = error("unused")
        override fun countTasksWithPriority(priorityId: Int): Int = error("unused")
        override fun deletePriority(priorityId: Int) = error("unused")
        override fun getWhitelist(): Set<String> = emptySet()
        override fun setWhitelisted(packageName: String, allowed: Boolean) = error("unused")
        override fun getCalendarView(): CalendarViewMode = error("unused")
        override fun setCalendarView(mode: CalendarViewMode) = error("unused")
        override fun wasPermissionsPromptShown(): Boolean = error("unused")
        override fun markPermissionsPromptShown() = error("unused")
    }

    private fun contrast(a: Color, b: Color): Double {
        fun lum(c: Color): Double {
            fun ch(v: Float) = if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
            return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
        }
        val l1 = lum(a); val l2 = lum(b)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }
}
