package com.example.antyprokrastynoinator_2000.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.common.AppHeader
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import java.time.LocalDate
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R

@Composable
fun CalendarScreen(
    taskList: List<Task>,
    viewMode: CalendarViewMode,
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit,
    onTaskClick: (Task) -> Unit
) {
    // Kliknięcie dnia w widoku tygodnia/miesiąca otwiera ten dzień.
    val openDay: (LocalDate) -> Unit = { day ->
        onDateChange(day)
        onViewModeChange(CalendarViewMode.DAY)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBlue)
            .padding(16.dp)
    ) {
        AppHeader(
            title = stringResource(R.string.app_title),
            navigationIcon = Icons.Filled.Menu,
            navigationDescription = stringResource(R.string.action_open_menu),
            onNavigationClick = onMenuClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        ViewModeSwitcher(selected = viewMode, onSelect = onViewModeChange)

        Spacer(modifier = Modifier.height(8.dp))

        when (viewMode) {
            CalendarViewMode.DAY -> DayView(taskList, selectedDate, onDateChange, onTaskClick)
            CalendarViewMode.WEEK -> WeekView(taskList, selectedDate, onDateChange, openDay, onTaskClick)
            CalendarViewMode.MONTH -> MonthView(taskList, selectedDate, onDateChange, openDay)
        }

        // PRZYCISK DODAJ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = IceBlue),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.action_add), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ViewModeSwitcher(selected: CalendarViewMode, onSelect: (CalendarViewMode) -> Unit) {
    val modes = CalendarViewMode.entries
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = NavyPrimary,
                    activeContentColor = IceBlue,
                    activeBorderColor = NavyPrimary,
                    inactiveContainerColor = IceBlueLight,
                    inactiveContentColor = NavyPrimary,
                    inactiveBorderColor = NavyPrimary
                ),
                label = { Text(stringResource(mode.labelRes), fontWeight = FontWeight.Bold) }
            )
        }
    }
}
