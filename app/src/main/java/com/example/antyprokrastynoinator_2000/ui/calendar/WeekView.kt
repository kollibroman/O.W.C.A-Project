package com.example.antyprokrastynoinator_2000.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val TIME_COLUMN_WIDTH = 40.dp
private const val DEFAULT_SCROLL_HOUR = 8

@Composable
fun ColumnScope.WeekView(
    taskList: List<Task>,
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val currentTime = rememberCurrentTime()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val today = LocalDate.now()

    val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (0L..6L).map { weekStart.plusDays(it) }

    WeekSelector(
        selectedDate = selectedDate,
        onDateSelected = onDateChange,
        onDayClick = onDayClick,
        leadingInset = TIME_COLUMN_WIDTH
    )

    // Na start pokazujemy okolice bieżącej godziny (albo 8:00).
    LaunchedEffect(weekStart) {
        val hour = if (today in days) (LocalTime.now().hour - 1).coerceAtLeast(0) else DEFAULT_SCROLL_HOUR
        listState.scrollToItem(0, with(density) { (HOUR_HEIGHT * hour).roundToPx() })
    }

    val gridLineColor = NavyPrimary.copy(alpha = 0.22f)
    val gridShape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)

    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .clip(gridShape)
            .background(IceBlueLight)
            .border(1.dp, NavyPrimary.copy(alpha = 0.35f), gridShape),
        state = listState
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column {
                    for (hour in 0..23) {
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .height(HOUR_HEIGHT)) {
                            Box(
                                modifier = Modifier
                                    .width(TIME_COLUMN_WIDTH)
                                    .fillMaxHeight()
                                    .border(0.5.dp, gridLineColor),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Text(
                                    text = "%02d:00".format(Locale.ROOT, hour),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            days.forEach { day ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            if (day == today) NavyPrimary.copy(alpha = 0.06f)
                                            else IceBlueLight
                                        )
                                        .border(0.5.dp, gridLineColor)
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.width(TIME_COLUMN_WIDTH))
                    days.forEach { day ->
                        BoxWithConstraints(modifier = Modifier.weight(1f).height(HOUR_HEIGHT * 24)) {
                            placeTasksForDay(taskList, day).forEach { pt ->
                                if (pt.durationMin > 0) {
                                    TaskBlock(pt, columnWidth = maxWidth, compact = true, onTaskClick = onTaskClick)
                                }
                            }
                            if (day == today) {
                                NowLine(currentTime, modifier = Modifier.zIndex(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
