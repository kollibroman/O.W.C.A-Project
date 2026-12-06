package com.example.antyprokrastynoinator_2000

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.antyprokrastynoinator_2000.data.Database
import com.example.antyprokrastynoinator_2000.ui.tasks.AddTaskScreen
import com.example.antyprokrastynoinator_2000.ui.theme.Antyprokrastynoinator_2000Theme
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.disableForceDark
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.viewmodel.CalendarViewModel

class TaskFormActivity : ComponentActivity() {

    private val database by lazy { Database(applicationContext) }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_CREATED = "extra_task_created"

        fun createIntent(context: Context, taskId: Int? = null): Intent {
            return Intent(context, TaskFormActivity::class.java).apply {
                if (taskId != null) {
                    putExtra(EXTRA_TASK_ID, taskId)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableForceDark()

        val editingTaskId = intent.getIntExtra(EXTRA_TASK_ID, -1)

        setContent {
            Antyprokrastynoinator_2000Theme {
                val calendarViewModel: CalendarViewModel = viewModel(
                    factory = CalendarViewModelFactory(database)
                )

                val taskList by calendarViewModel.taskList.collectAsState()
                val priorityList by calendarViewModel.priorityList.collectAsState()
                val taskToEdit = remember(taskList, editingTaskId) {
                    if (editingTaskId != -1) taskList.find { it.id == editingTaskId } else null
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = IceBlue,
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = stringResource(
                                        if (editingTaskId == -1) R.string.task_form_title_new
                                        else R.string.task_form_title_edit
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = NavyPrimary,
                                titleContentColor = IceBlue,
                                navigationIconContentColor = IceBlue
                            )
                        )
                    }
                ) { innerPadding ->
                    AddTaskScreen(
                        modifier = Modifier.padding(innerPadding),
                        priorities = priorityList,
                        taskToEdit = taskToEdit,
                        onSaveTask = { savedTask ->
                            val success = if (taskToEdit != null) {
                                calendarViewModel.updateTask(savedTask)
                            } else {
                                calendarViewModel.addTask(savedTask)
                            }

                            if (success) {
                                setResult(
                                    RESULT_OK,
                                    Intent().putExtra(EXTRA_TASK_CREATED, taskToEdit == null)
                                )
                                finish()
                                null
                            } else {
                                getString(R.string.error_task_collision)
                            }
                        }
                    )
                }
            }
        }
    }
}