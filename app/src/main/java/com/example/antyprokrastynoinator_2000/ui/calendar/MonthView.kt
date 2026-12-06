package com.example.antyprokrastynoinator_2000.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.utils.occursOn
import com.example.antyprokrastynoinator_2000.utils.readableContentColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R
import androidx.compose.ui.res.stringArrayResource

private val POLISH_LOCALE = Locale.forLanguageTag("pl-PL")
private const val MAX_CHIPS_PER_DAY = 3

@Composable
fun ColumnScope.MonthView(
    taskList: List<Task>,
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onDayClick: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val monthStart = selectedDate.withDayOfMonth(1)
    val gridStart = monthStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val gridEnd = monthStart.plusMonths(1).minusDays(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
    val weeks = generateSequence(gridStart) { it.plusWeeks(1) }
        .takeWhile { !it.isAfter(gridEnd) }
        .map { weekStart -> (0L..6L).map { weekStart.plusDays(it) } }
        .toList()

    val monthName = monthStart.month.getDisplayName(TextStyle.FULL_STANDALONE, POLISH_LOCALE)
        .replaceFirstChar { it.titlecase(POLISH_LOCALE) }
    val monthTitle = stringResource(R.string.month_title, monthName, monthStart.year)
    val dayNames = stringArrayResource(R.array.week_day_short_names)

    // NAGŁÓWEK MIESIĄCA
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(NavyPrimary)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onDateChange(selectedDate.minusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, tint = IceBlue, contentDescription = stringResource(R.string.calendar_previous_month))
            }
            Text(
                text = monthTitle,
                color = IceBlue,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onDateChange(today) }
                    .padding(vertical = 8.dp)
            )
            IconButton(onClick = { onDateChange(selectedDate.plusMonths(1)) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, tint = IceBlue, contentDescription = stringResource(R.string.calendar_next_month))
            }
        }
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)) {
            dayNames.forEach { name ->
                Text(
                    text = name,
                    color = IceBlue,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // SIATKA MIESIĄCA
    val gridLineColor = NavyPrimary.copy(alpha = 0.22f)
    val gridShape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(gridShape)
            .background(IceBlueLight)
            .border(1.dp, NavyPrimary.copy(alpha = 0.35f), gridShape)
    ) {
        weeks.forEach { week ->
            Row(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()) {
                week.forEach { day ->
                    MonthDayCell(
                        day = day,
                        tasks = taskList.filter { it.occursOn(day) }.sortedBy { it.start },
                        inCurrentMonth = day.month == monthStart.month,
                        isToday = day == today,
                        isSelected = day == selectedDate,
                        gridLineColor = gridLineColor,
                        onClick = { onDayClick(day) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthDayCell(
    day: LocalDate,
    tasks: List<Task>,
    inCurrentMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    gridLineColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberShape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(if (isSelected) IceBlue else Color.Transparent)
            .border(0.5.dp, gridLineColor)
            .clickable(onClick = onClick)
            .clipToBounds()
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = day.dayOfMonth.toString(),
            color = if (isToday) IceBlue else NavyPrimary.copy(alpha = if (inCurrentMonth) 1f else 0.4f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clip(numberShape)
                .background(if (isToday) NavyPrimary else Color.Transparent)
                .padding(horizontal = 4.dp)
        )
        tasks.take(MAX_CHIPS_PER_DAY).forEach { task ->
            Text(
                text = task.taskName,
                color = readableContentColor(task.priority.color),
                fontSize = 9.sp,
                lineHeight = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(3.dp))
                    .background(task.priority.color)
                    .padding(horizontal = 2.dp)
            )
        }
        if (tasks.size > MAX_CHIPS_PER_DAY) {
            Text(
                text = stringResource(R.string.calendar_more_tasks, tasks.size - MAX_CHIPS_PER_DAY),
                color = NavyPrimary,
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
