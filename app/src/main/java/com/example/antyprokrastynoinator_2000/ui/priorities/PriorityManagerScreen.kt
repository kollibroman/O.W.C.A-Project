package com.example.antyprokrastynoinator_2000.ui.priorities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.Priority
import com.example.antyprokrastynoinator_2000.ui.common.AppHeader
import com.example.antyprokrastynoinator_2000.ui.theme.ErrorRed
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.ui.theme.PriorityPalette
import com.example.antyprokrastynoinator_2000.utils.parseColorString
import com.example.antyprokrastynoinator_2000.utils.readableContentColor
import com.example.antyprokrastynoinator_2000.utils.toColorString
import com.example.antyprokrastynoinator_2000.viewmodel.PriorityDeleteResult

@Composable
fun PriorityManagerScreen(
    priorities: List<Priority>,
    onBack: () -> Unit,
    onAdd: (Priority) -> Unit,
    onUpdate: (Priority) -> Unit,
    onMove: (priorityId: Int, direction: Int) -> Unit,
    onDelete: (priorityId: Int) -> PriorityDeleteResult
) {
    // null = zamknięty, id 0 = nowy priorytet
    var editing by remember { mutableStateOf<Priority?>(null) }
    var toDelete by remember { mutableStateOf<Priority?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBlue)
            .padding(16.dp)
    ) {
        AppHeader(
            title = "Priorytety",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            navigationDescription = "Wróć",
            onNavigationClick = onBack
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Kolejność = ważność (najważniejszy na górze). Zadanie nie może nachodzić na zadanie o tym samym lub ważniejszym priorytecie.",
            color = NavyPrimary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(priorities, key = { _, p -> p.id }) { index, priority ->
                PriorityRow(
                    priority = priority,
                    canMoveUp = index > 0,
                    canMoveDown = index < priorities.lastIndex,
                    onMoveUp = { onMove(priority.id, -1) },
                    onMoveDown = { onMove(priority.id, 1) },
                    onEdit = { editing = priority },
                    onDelete = { toDelete = priority }
                )
            }
        }

        Button(
            onClick = {
                editing = Priority(id = 0, name = "", color = PriorityPalette.first(), alarmOn = true)
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = IceBlue),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("Nowy priorytet", fontWeight = FontWeight.Bold)
        }
    }

    editing?.let { priority ->
        PriorityEditorDialog(
            initial = priority,
            onDismiss = { editing = null },
            onSave = { saved ->
                if (saved.id == 0) onAdd(saved) else onUpdate(saved)
                editing = null
            }
        )
    }

    toDelete?.let { priority ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            containerColor = IceBlueLight,
            title = { Text("Usunąć priorytet?", color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Czy na pewno chcesz usunąć priorytet \"${priority.name}\"?", color = NavyPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    message = when (val result = onDelete(priority.id)) {
                        PriorityDeleteResult.Deleted -> null
                        PriorityDeleteResult.LastPriority -> "Musi zostać przynajmniej jeden priorytet."
                        is PriorityDeleteResult.InUse ->
                            "Tego priorytetu używa zadań: ${result.taskCount}. Zmień im priorytet albo je usuń, zanim usuniesz priorytet."
                    }
                    toDelete = null
                }) { Text("Usuń", color = ErrorRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Anuluj", color = NavyPrimary) }
            }
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            containerColor = IceBlueLight,
            title = { Text("Nie można usunąć", color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(text, color = NavyPrimary) },
            confirmButton = {
                TextButton(onClick = { message = null }) {
                    Text("OK", color = NavyPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PriorityRow(
    priority: Priority,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = IceBlueLight),
        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Podgląd, jak priorytet wygląda na kafelku zadania.
            PriorityChip(priority.name.ifBlank { "?" }, priority.color, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (priority.alarmOn) "blokuje" else "bez blokady",
                color = NavyPrimary.copy(alpha = 0.75f),
                fontSize = 11.sp
            )
            Column {
                IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Ważniejszy", tint = NavyPrimary.copy(alpha = if (canMoveUp) 1f else 0.3f))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Mniej ważny", tint = NavyPrimary.copy(alpha = if (canMoveDown) 1f else 0.3f))
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edytuj", tint = NavyPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Usuń", tint = ErrorRed)
            }
        }
    }
}

@Composable
private fun PriorityChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = readableContentColor(color),
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

@Composable
private fun PriorityEditorDialog(
    initial: Priority,
    onDismiss: () -> Unit,
    onSave: (Priority) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var color by remember { mutableStateOf(initial.color) }
    var hexText by remember { mutableStateOf(initial.color.toColorString().takeLast(6)) }
    var alarmOn by remember { mutableStateOf(initial.alarmOn) }
    var error by remember { mutableStateOf<String?>(null) }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedTextColor = NavyPrimary,
        unfocusedTextColor = NavyPrimary,
        focusedBorderColor = NavyPrimary,
        unfocusedBorderColor = NavyPrimary.copy(alpha = 0.6f),
        focusedLabelColor = NavyPrimary,
        unfocusedLabelColor = NavyPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IceBlueLight,
        title = {
            Text(
                if (initial.id == 0) "Nowy priorytet" else "Edytuj priorytet",
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Nazwa") },
                    singleLine = true,
                    colors = inputColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kolor", color = NavyPrimary, fontWeight = FontWeight.Bold)
                PriorityPalette.chunked(8).forEach { rowColors ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowColors.forEach { swatch ->
                            val selected = swatch == color
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selected) 2.dp else 0.dp,
                                        color = if (selected) NavyPrimary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        color = swatch
                                        hexText = swatch.toColorString().takeLast(6)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Wybrany",
                                        tint = readableContentColor(swatch),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = hexText,
                    onValueChange = { input ->
                        val cleaned = input.removePrefix("#").filter { it.isLetterOrDigit() }.take(6).uppercase()
                        hexText = cleaned
                        if (cleaned.length == 6 && cleaned.all { it in "0123456789ABCDEF" }) {
                            color = parseColorString(cleaned)
                        }
                    },
                    label = { Text("Własny kolor (HEX)") },
                    prefix = { Text("#", color = NavyPrimary) },
                    singleLine = true,
                    colors = inputColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Podgląd", color = NavyPrimary, fontWeight = FontWeight.Bold)
                PriorityChip(name.ifBlank { "Przykładowe zadanie" }, color, Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Blokuj aplikacje", color = NavyPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            "W trakcie zadań z tym priorytetem inne aplikacje będą blokowane",
                            color = NavyPrimary.copy(alpha = 0.75f),
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = alarmOn,
                        onCheckedChange = { alarmOn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = IceBlue,
                            checkedTrackColor = NavyPrimary,
                            uncheckedThumbColor = NavyPrimary,
                            uncheckedTrackColor = IceBlue,
                            uncheckedBorderColor = NavyPrimary
                        )
                    )
                }

                error?.let { Text(it, color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    error = "Podaj nazwę priorytetu"
                } else {
                    onSave(initial.copy(name = name.trim(), color = color, alarmOn = alarmOn))
                }
            }) { Text("Zapisz", color = NavyPrimary, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj", color = NavyPrimary) }
        }
    )
}
