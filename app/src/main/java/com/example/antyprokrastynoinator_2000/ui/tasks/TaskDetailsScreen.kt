package com.example.antyprokrastynoinator_2000.ui.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.ui.theme.ErrorRed
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.utils.formatForTask
import com.example.antyprokrastynoinator_2000.utils.readableContentColor
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R

@Composable
fun TaskDetailsScreen(
    task: Task,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IceBlue)
            .padding(20.dp)
    ) {
        Text(
            text = task.taskName,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.details_description), fontWeight = FontWeight.Bold, color = NavyPrimary)
        Text(
            text = task.description.ifBlank { stringResource(R.string.details_no_description) },
            fontSize = 16.sp,
            color = NavyPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.details_term), fontWeight = FontWeight.Bold, color = NavyPrimary)
        Text(stringResource(R.string.details_from, task.start.formatForTask()), color = NavyPrimary)
        Text(stringResource(R.string.details_to, task.end.formatForTask()), color = NavyPrimary)

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.details_priority), fontWeight = FontWeight.Bold, color = NavyPrimary)
        Text(
            text = task.priority.name,
            color = readableContentColor(task.priority.color),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(task.priority.color)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.details_subtasks), fontWeight = FontWeight.Bold, color = NavyPrimary)

        if (task.miniTasks.isEmpty()) {
            Text(stringResource(R.string.details_no_subtasks), color = NavyPrimary)
        } else {
            task.miniTasks.forEach { miniTask ->
                Text(
                    text = stringResource(
                        if (miniTask.done) R.string.details_subtask_done else R.string.details_subtask_todo,
                        miniTask.name
                    ),
                    color = NavyPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBackClick,
                border = BorderStroke(1.5.dp, NavyPrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = IceBlueLight,
                    contentColor = NavyPrimary
                )
            ) {
                Text(stringResource(R.string.action_back), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onEditClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = IceBlue
                )
            ) {
                Text(stringResource(R.string.action_edit), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { showDeleteConfirmation = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = Color.White
                )
            ) {
                Text(stringResource(R.string.action_delete), fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = IceBlueLight,
            title = {
                Text(stringResource(R.string.delete_dialog_title), color = NavyPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(stringResource(R.string.delete_dialog_text, task.taskName), color = NavyPrimary)
            },
            confirmButton = {
                TextButton(onClick = onDeleteClick) {
                    Text(stringResource(R.string.action_delete), color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(stringResource(R.string.action_cancel), color = NavyPrimary)
                }
            }
        )
    }
}