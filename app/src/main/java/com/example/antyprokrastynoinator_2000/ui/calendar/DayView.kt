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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val DayDateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@Composable
fun ColumnScope.DayView(
    taskList: List<Task>,
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val currentTime = rememberCurrentTime()
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    WeekSelector(selectedDate = selectedDate, onDateSelected = onDateChange)

    HorizontalDivider(thickness = 1.dp, color = IceBlue.copy(alpha = 0.25f))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyPrimary),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onDateChange(selectedDate.minusDays(1)) }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, tint = IceBlue, contentDescription = "Poprzedni dzień")
        }
        Text(
            text = "Godziny",
            color = IceBlue,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .padding(6.dp)
        )
        Text(
            text = selectedDate.format(DayDateFormat),
            color = IceBlue,
            modifier = Modifier
                .weight(3f)
                .padding(8.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        IconButton(onClick = { onDateChange(selectedDate.plusDays(1)) }) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, tint = IceBlue, contentDescription = "Następny dzień")
        }
    }

    val placedTasks = placeTasksForDay(taskList, selectedDate)

    // Przewinięcie do najbliższego (lub trwającego) zadania.
    LaunchedEffect(selectedDate, placedTasks) {
        if (placedTasks.isNotEmpty()) {
            val now = LocalTime.now()
            val currentMinute = if (selectedDate == LocalDate.now()) now.hour * 60 + now.minute else 0
            val target = placedTasks
                .filter { it.startMin + it.durationMin > currentMinute }
                .minOfOrNull { it.startMin } ?: 0
            listState.animateScrollToItem(0, with(density) { target.dp.roundToPx() })
        }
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
                            .height(HourHeight)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, gridLineColor)
                                    .padding(5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "%02d:00".format(hour),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(3f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, gridLineColor)
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.weight(1f))
                    BoxWithConstraints(modifier = Modifier.weight(3f).height(HourHeight * 24)) {
                        placedTasks.forEach { pt ->
                            if (pt.durationMin > 0) {
                                TaskBlock(pt, columnWidth = maxWidth, compact = false, onTaskClick = onTaskClick)
                            }
                        }
                    }
                }

                if (selectedDate == LocalDate.now()) {
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f)) {
                        Spacer(modifier = Modifier.weight(1f))
                        NowLine(currentTime, modifier = Modifier.weight(3f))
                    }
                }
            }
        }
    }
}
