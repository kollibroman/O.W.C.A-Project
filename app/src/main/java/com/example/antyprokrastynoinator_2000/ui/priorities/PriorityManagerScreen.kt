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
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R

private const val PALETTE_COLUMNS = 8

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
    var deleteError by remember { mutableStateOf<PriorityDeleteResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBlue)
            .padding(16.dp)
    ) {
        AppHeader(
            title = stringResource(R.string.priorities_title),
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            navigationDescription = stringResource(R.string.action_back),
            onNavigationClick = onBack
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.priorities_hint),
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
            Text(stringResource(R.string.priorities_new), fontWeight = FontWeight.Bold)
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
            title = { Text(stringResource(R.string.priorities_delete_title), color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.priorities_delete_text, priority.name), color = NavyPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    deleteError = onDelete(priority.id).takeIf { it != PriorityDeleteResult.Deleted }
                    toDelete = null
                }) { Text(stringResource(R.string.action_delete), color = ErrorRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.action_cancel), color = NavyPrimary) }
            }
        )
    }

    deleteError?.let { result ->
        val text = when (result) {
            is PriorityDeleteResult.InUse -> stringResource(R.string.priorities_in_use, result.taskCount)
            else -> stringResource(R.string.priorities_last_one)
        }
        AlertDialog(
            onDismissRequest = { deleteError = null },
            containerColor = IceBlueLight,
            title = { Text(stringResource(R.string.priorities_cannot_delete), color = NavyPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(text, color = NavyPrimary) },
            confirmButton = {
                TextButton(onClick = { deleteError = null }) {
                    Text(stringResource(R.string.action_ok), color = NavyPrimary, fontWeight = FontWeight.Bold)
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
            PriorityChip(priority.name.ifBlank { stringResource(R.string.priorities_unnamed) }, priority.color, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(if (priority.alarmOn) R.string.priorities_blocks else R.string.priorities_no_block),
                color = NavyPrimary.copy(alpha = 0.75f),
                fontSize = 11.sp
            )
            Column {
                IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = stringResource(R.string.priorities_more_important), tint = NavyPrimary.copy(alpha = if (canMoveUp) 1f else 0.3f))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(R.string.priorities_less_important), tint = NavyPrimary.copy(alpha = if (canMoveDown) 1f else 0.3f))
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.action_edit), tint = NavyPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete), tint = ErrorRed)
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
    val nameError = stringResource(R.string.priorities_error_name)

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
                stringResource(if (initial.id == 0) R.string.priorities_new else R.string.priorities_edit),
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
                    label = { Text(stringResource(R.string.priorities_name)) },
                    singleLine = true,
                    colors = inputColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(stringResource(R.string.priorities_color), color = NavyPrimary, fontWeight = FontWeight.Bold)
                PriorityPalette.chunked(PALETTE_COLUMNS).forEach { rowColors ->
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
                                        contentDescription = stringResource(R.string.priorities_selected),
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
                    label = { Text(stringResource(R.string.priorities_custom_color)) },
                    prefix = { Text(stringResource(R.string.priorities_hex_prefix), color = NavyPrimary) },
                    singleLine = true,
                    colors = inputColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(stringResource(R.string.priorities_preview), color = NavyPrimary, fontWeight = FontWeight.Bold)
                PriorityChip(name.ifBlank { stringResource(R.string.priorities_preview_sample) }, color, Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.priorities_block_apps), color = NavyPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.priorities_block_apps_hint),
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
                    error = nameError
                } else {
                    onSave(initial.copy(name = name.trim(), color = color, alarmOn = alarmOn))
                }
            }) { Text(stringResource(R.string.action_save), color = NavyPrimary, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = NavyPrimary) }
        }
    )
}
