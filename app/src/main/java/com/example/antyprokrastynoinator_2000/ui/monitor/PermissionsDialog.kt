package com.example.antyprokrastynoinator_2000.ui.monitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import com.example.antyprokrastynoinator_2000.ui.theme.SuccessGreen

data class PermissionState(
    val hasUsageAccess: Boolean,
    val canDrawOverlays: Boolean,
    val hasNotifications: Boolean
) {
    val monitoringReady: Boolean get() = hasUsageAccess && canDrawOverlays
    val allGranted: Boolean get() = monitoringReady && hasNotifications
}

@Composable
fun PermissionsDialog(
    state: PermissionState,
    onGrantUsageAccess: () -> Unit,
    onGrantOverlay: () -> Unit,
    onGrantNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IceBlueLight,
        title = {
            Text("Blokowanie rozpraszaczy", color = NavyPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (state.allGranted) {
                        "Wszystko gotowe – w trakcie zadań inne aplikacje będą blokowane."
                    } else {
                        "Aby w trakcie zadania blokować inne aplikacje, aplikacja potrzebuje uprawnień:"
                    },
                    color = NavyPrimary
                )
                PermissionRow("Dostęp do danych o użyciu", state.hasUsageAccess, onGrantUsageAccess)
                PermissionRow("Wyświetlanie nad innymi aplikacjami", state.canDrawOverlays, onGrantOverlay)
                PermissionRow("Powiadomienia", state.hasNotifications, onGrantNotifications)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    if (state.allGranted) "Gotowe" else "Później",
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun PermissionRow(label: String, granted: Boolean, onGrant: () -> Unit) {
    if (granted) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Nadane", tint = SuccessGreen)
            Spacer(Modifier.width(8.dp))
            Text(label, color = NavyPrimary)
        }
    } else {
        Button(
            onClick = onGrant,
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = IceBlue),
            modifier = Modifier.fillMaxWidth()
        ) { Text(label, fontWeight = FontWeight.Bold) }
    }
}
