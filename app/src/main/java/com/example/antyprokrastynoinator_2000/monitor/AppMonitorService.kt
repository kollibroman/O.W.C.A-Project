package com.example.antyprokrastynoinator_2000.monitor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.antyprokrastynoinator_2000.MainActivity
import com.example.antyprokrastynoinator_2000.R
import com.example.antyprokrastynoinator_2000.data.Database
import com.example.antyprokrastynoinator_2000.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitorJob: Job? = null
    private lateinit var database: Database
    private lateinit var detector: ForegroundAppDetector
    private lateinit var overlay: BlockingOverlay
    private lateinit var systemAllowedPackages: Set<String>

    override fun onCreate() {
        super.onCreate()
        database = Database(applicationContext)
        detector = ForegroundAppDetector(this)
        systemAllowedPackages = ForegroundAppDetector.allowedPackages(this)
        overlay = BlockingOverlay(this, onReturnToTask = ::returnToTask)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
        )
        startMonitoring()
        return START_NOT_STICKY
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            while (isActive) {
                withContext(Dispatchers.IO) { TaskRepository.refresh(database) }
                if (!checkForegroundApp()) break
                delay(CHECK_INTERVAL_MS)
            }
        }
    }

    // Zwraca false, gdy serwis się zatrzymuje.
    private fun checkForegroundApp(): Boolean {
        if (!TaskRepository.hasUpcomingOrActiveTask()) {
            stopSelf()
            return false
        }

        val activeTask = TaskRepository.activeTask()
        val screenOn = getSystemService(PowerManager::class.java).isInteractive
        if (activeTask == null || !screenOn || !MonitorPermissions.isMonitoringReady(this)) {
            overlay.hide()
            return true
        }

        val foreground = detector.currentForegroundPackage()
        val allowed = foreground == null ||
                foreground in systemAllowedPackages ||
                foreground in TaskRepository.whitelistedPackages.value
        if (!allowed) {
            overlay.show(activeTask)
        } else {
            overlay.hide()
        }
        return true
    }

    private fun returnToTask() {
        overlay.hide()
        startActivity(
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.monitor_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = getString(R.string.monitor_channel_description) }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(getString(R.string.monitor_notification_title))
        .setContentText(getString(R.string.monitor_notification_text))
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    override fun onDestroy() {
        serviceScope.cancel()
        overlay.hide()
        database.close()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "app_monitor"
        private const val NOTIFICATION_ID = 1001
        private const val CHECK_INTERVAL_MS = 2_000L

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, AppMonitorService::class.java)
            )
        }
    }
}
