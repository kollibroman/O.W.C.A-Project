package com.example.antyprokrastynoinator_2000.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.PlacedTask
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.NowIndicator
import com.example.antyprokrastynoinator_2000.utils.assignTaskColumns
import com.example.antyprokrastynoinator_2000.utils.endMinuteOn
import com.example.antyprokrastynoinator_2000.utils.occursOn
import com.example.antyprokrastynoinator_2000.utils.readableContentColor
import com.example.antyprokrastynoinator_2000.utils.startMinuteOn
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

// 1 minuta = 1 dp, więc godzina ma 60 dp.
internal val HOUR_HEIGHT = 60.dp
private val MIN_TASK_HEIGHT = 18.dp
private const val CLOCK_REFRESH_INTERVAL_MS = 60_000L
private const val DESCRIPTION_MIN_DURATION_MIN = 40

@Composable
internal fun rememberCurrentTime(): LocalTime {
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(CLOCK_REFRESH_INTERVAL_MS)
        }
    }
    return currentTime
}

// Zadania danego dnia rozmieszczone w kolumnach (nakładające się obok siebie).
internal fun placeTasksForDay(taskList: List<Task>, day: LocalDate): List<PlacedTask> {
    val sorted = taskList.filter { it.occursOn(day) }.map { task ->
        val startMin = task.startMinuteOn(day)
        PlacedTask(task, startMin, task.endMinuteOn(day) - startMin)
    }.sortedWith(compareBy({ it.startMin }, { -(it.startMin + it.durationMin) }))
    return assignTaskColumns(sorted)
}

@Composable
internal fun TaskBlock(
    placed: PlacedTask,
    columnWidth: Dp,
    compact: Boolean,
    onTaskClick: (Task) -> Unit
) {
    val task = placed.task
    val background = task.priority.color
    val content = readableContentColor(background)
    val blockWidth = columnWidth / placed.totalColumns

    Card(
        modifier = Modifier
            .size(width = blockWidth, height = maxOf(placed.durationMin.dp, MIN_TASK_HEIGHT))
            .offset(x = blockWidth * placed.column, y = placed.startMin.dp)
            .padding(horizontal = if (compact) 1.dp else 2.dp, vertical = 1.dp)
            .clickable { onTaskClick(task) },
        shape = RoundedCornerShape(if (compact) 4.dp else 8.dp),
        colors = CardDefaults.cardColors(containerColor = background, contentColor = content)
    ) {
        Column(modifier = Modifier.padding(if (compact) 2.dp else 6.dp)) {
            Text(
                text = task.taskName,
                color = content,
                fontSize = if (compact) 10.sp else 13.sp,
                lineHeight = if (compact) 11.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = if (compact) 3 else 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact && task.description.isNotEmpty() && placed.durationMin >= DESCRIPTION_MIN_DURATION_MIN) {
                Text(
                    text = task.description,
                    color = content.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Linia aktualnej godziny (kropka + kreska).
@Composable
internal fun NowLine(currentTime: LocalTime, modifier: Modifier = Modifier) {
    val currentMinute = currentTime.hour * 60 + currentTime.minute
    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = currentMinute.dp - 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(NowIndicator)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(NowIndicator)
        )
    }
}
