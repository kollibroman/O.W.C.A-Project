package com.example.antyprokrastynoinator_2000

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.antyprokrastynoinator_2000.data.Database
import com.example.antyprokrastynoinator_2000.data.TaskDataSource
import com.example.antyprokrastynoinator_2000.data.TaskRepository
import com.example.antyprokrastynoinator_2000.model.Task
import com.example.antyprokrastynoinator_2000.monitor.AppMonitorService
import com.example.antyprokrastynoinator_2000.monitor.MonitorPermissions
import com.example.antyprokrastynoinator_2000.ui.calendar.CalendarScreen
import com.example.antyprokrastynoinator_2000.ui.drawer.AppDrawer
import com.example.antyprokrastynoinator_2000.ui.drawer.AppScreen
import com.example.antyprokrastynoinator_2000.ui.monitor.PermissionState
import com.example.antyprokrastynoinator_2000.ui.monitor.PermissionsDialog
import com.example.antyprokrastynoinator_2000.ui.priorities.PriorityManagerScreen
import com.example.antyprokrastynoinator_2000.ui.tasks.TaskDetailsScreen
import com.example.antyprokrastynoinator_2000.ui.theme.Antyprokrastynoinator_2000Theme
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.disableForceDark
import com.example.antyprokrastynoinator_2000.ui.whitelist.WhitelistScreen
import com.example.antyprokrastynoinator_2000.viewmodel.CalendarViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarViewModelFactory(private val db: TaskDataSource) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalendarViewModel(db) as T
        }
        throw IllegalArgumentException("Nieznana klasa ViewModelu")
    }
}

class MainActivity : ComponentActivity() {
    private val database by lazy { Database(applicationContext) }

    // Zwiększane po powrocie z ustawień systemowych, żeby odświeżyć stan uprawnień.
    private var permissionRefresh by mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        permissionRefresh++
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableForceDark()

        setContent {
            Antyprokrastynoinator_2000Theme {
                val context = LocalContext.current
                val calendarViewModel: CalendarViewModel = viewModel(
                    factory = CalendarViewModelFactory(database)
                )

                val taskList by calendarViewModel.taskList.collectAsState()
                val priorityList by calendarViewModel.priorityList.collectAsState()
                val whitelist by calendarViewModel.whitelist.collectAsState()
                val viewMode by calendarViewModel.viewMode.collectAsState()

                var selectedTask by remember { mutableStateOf<Task?>(null) }
                var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.CALENDAR) }
                var showPermissionsDialog by rememberSaveable { mutableStateOf(false) }
                var notificationRequested by rememberSaveable { mutableStateOf(false) }

                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val permissionState = remember(permissionRefresh) {
                    PermissionState(
                        hasUsageAccess = MonitorPermissions.hasUsageAccess(context),
                        canDrawOverlays = MonitorPermissions.canDrawOverlays(context),
                        hasNotifications = MonitorPermissions.hasNotificationPermission(context)
                    )
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { permissionRefresh++ }

                // Uprawnienia pytamy dopiero przy pierwszym dodaniu zadania, a nie na starcie.
                val taskFormLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val created = result.resultCode == RESULT_OK &&
                            result.data?.getBooleanExtra(TaskFormActivity.EXTRA_TASK_CREATED, false) == true
                    if (created && calendarViewModel.shouldAskForPermissions()) {
                        calendarViewModel.markPermissionsAsked()
                        if (!permissionState.allGranted) showPermissionsDialog = true
                    }
                }

                LaunchedEffect(taskList, permissionState.monitoringReady) {
                    if (permissionState.monitoringReady && TaskRepository.hasUpcomingOrActiveTask()) {
                        AppMonitorService.start(context)
                    }
                }

                BackHandler(enabled = drawerState.isOpen || currentScreen != AppScreen.CALENDAR) {
                    if (drawerState.isOpen) scope.launch { drawerState.close() }
                    else currentScreen = AppScreen.CALENDAR
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        AppDrawer(
                            currentScreen = currentScreen,
                            viewMode = viewMode,
                            permissionsMissing = !permissionState.allGranted,
                            onViewModeSelected = { mode ->
                                calendarViewModel.setViewMode(mode)
                                currentScreen = AppScreen.CALENDAR
                                scope.launch { drawerState.close() }
                            },
                            onScreenSelected = { screen ->
                                currentScreen = screen
                                scope.launch { drawerState.close() }
                            },
                            onPermissionsClick = {
                                showPermissionsDialog = true
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .systemBarsPadding(),
                        color = IceBlue
                    ) {
                        when (currentScreen) {
                            AppScreen.CALENDAR -> CalendarScreen(
                                taskList = taskList,
                                viewMode = viewMode,
                                selectedDate = selectedDate,
                                onDateChange = { selectedDate = it },
                                onViewModeChange = calendarViewModel::setViewMode,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onAddClick = {
                                    taskFormLauncher.launch(TaskFormActivity.createIntent(context))
                                },
                                onTaskClick = { task -> selectedTask = task }
                            )

                            AppScreen.PRIORITIES -> PriorityManagerScreen(
                                priorities = priorityList,
                                onBack = { currentScreen = AppScreen.CALENDAR },
                                onAdd = calendarViewModel::addPriority,
                                onUpdate = calendarViewModel::updatePriority,
                                onMove = calendarViewModel::movePriority,
                                onDelete = calendarViewModel::deletePriority
                            )

                            AppScreen.WHITELIST -> WhitelistScreen(
                                whitelist = whitelist,
                                onToggle = calendarViewModel::setWhitelisted,
                                onBack = { currentScreen = AppScreen.CALENDAR }
                            )
                        }
                    }
                }

                if (showPermissionsDialog) {
                    PermissionsDialog(
                        state = permissionState,
                        onGrantUsageAccess = {
                            context.startActivity(MonitorPermissions.usageAccessSettingsIntent())
                        },
                        onGrantOverlay = {
                            context.startActivity(MonitorPermissions.overlaySettingsIntent(context))
                        },
                        onGrantNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationRequested) {
                                notificationRequested = true
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                context.startActivity(MonitorPermissions.notificationSettingsIntent(context))
                            }
                        },
                        onDismiss = { showPermissionsDialog = false }
                    )
                }

                selectedTask?.let { task ->
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { selectedTask = null },
                        sheetState = sheetState,
                        containerColor = IceBlue,
                        dragHandle = null
                    ) {
                        TaskDetailsScreen(
                            task = task,
                            onEditClick = {
                                selectedTask = null
                                taskFormLauncher.launch(TaskFormActivity.createIntent(context, task.id))
                            },
                            onBackClick = { selectedTask = null },
                            onDeleteClick = {
                                calendarViewModel.deleteTask(task.id)
                                selectedTask = null
                            }
                        )
                    }
                }
            }
        }
    }
}
