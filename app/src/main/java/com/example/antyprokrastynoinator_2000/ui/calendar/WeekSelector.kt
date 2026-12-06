package com.example.antyprokrastynoinator_2000.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R
import androidx.compose.ui.res.stringArrayResource

private val WEEK_SELECTOR_BACKGROUND = NavyPrimary
private val SHORT_WEEK_FORMAT = DateTimeFormatter.ofPattern("dd.MM")
private val FULL_WEEK_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private const val DAYS_IN_WEEK = 7

@Composable
fun WeekSelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    onDayClick: (LocalDate) -> Unit = onDateSelected,
    leadingInset: Dp? = null
) {
    var showWeekPicker by remember { mutableStateOf(false) }

    val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekEnd = weekStart.plusDays(DAYS_IN_WEEK - 1L)

    if (showWeekPicker) {
        WeekPickerDialog(
            initialDate = selectedDate,
            onConfirm = { date ->
                onDateSelected(date)
                showWeekPicker = false
            },
            onDismiss = { showWeekPicker = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(WEEK_SELECTOR_BACKGROUND)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onDateSelected(selectedDate.minusWeeks(1)) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    tint = IceBlue,
                    contentDescription = stringResource(R.string.week_previous)
                )
            }

            Text(
                text = stringResource(
                    R.string.week_range,
                    weekStart.format(SHORT_WEEK_FORMAT),
                    weekEnd.format(FULL_WEEK_FORMAT)
                ),
                color = IceBlue,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showWeekPicker = true }
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = { onDateSelected(selectedDate.plusWeeks(1)) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    tint = IceBlue,
                    contentDescription = stringResource(R.string.week_next)
                )
            }
        }

        WeekDaysRow(
            weekStart = weekStart,
            selectedDate = selectedDate,
            onDayClick = onDayClick,
            leadingInset = leadingInset
        )
    }
}

@Composable
private fun WeekDaysRow(
    weekStart: LocalDate,
    selectedDate: LocalDate,
    onDayClick: (LocalDate) -> Unit,
    leadingInset: Dp?
) {
    val today = LocalDate.now()
    val dayNames = stringArrayResource(R.array.week_day_short_names)
    val dayShape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = leadingInset ?: 4.dp, end = if (leadingInset != null) 0.dp else 4.dp, bottom = 8.dp)
    ) {
        for (i in 0 until DAYS_IN_WEEK) {
            val day = weekStart.plusDays(i.toLong())
            val isSelected = day == selectedDate
            val textColor = if (isSelected) NavyPrimary else IceBlue

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(2.dp)
                    .clip(dayShape)
                    .background(if (isSelected) IceBlue else Color.Transparent)
                    .then(
                        if (day == today && !isSelected) Modifier.border(1.dp, IceBlue, dayShape)
                        else Modifier
                    )
                    .clickable { onDayClick(day) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = dayNames[i], color = textColor, fontSize = 12.sp)
                Text(
                    text = day.dayOfMonth.toString(),
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeekPickerDialog(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = datePickerState.selectedDateMillis
                if (millis != null) {
                    onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                } else {
                    onDismiss()
                }
            }) {
                Text(stringResource(R.string.action_choose), color = NavyPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = NavyPrimary)
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = stringResource(R.string.week_picker_title),
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                )
            }
        )
    }
}