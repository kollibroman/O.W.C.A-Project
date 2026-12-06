package com.example.antyprokrastynoinator_2000.monitor

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    // Aplikacje systemowe (launcher, telefon, ustawienia) są zawsze dozwolone.
    val alwaysAllowed: Boolean
)

object InstalledApps {

    // Aplikacje widoczne w launcherze (wymaga wpisu <queries> w manifeście na Androidzie 11+).
    fun launchable(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val alwaysAllowed = ForegroundAppDetector.allowedPackages(context)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        return ForegroundAppDetector.queryActivities(pm, launcherIntent, 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                InstalledApp(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString(),
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                    alwaysAllowed = pkg in alwaysAllowed
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}
