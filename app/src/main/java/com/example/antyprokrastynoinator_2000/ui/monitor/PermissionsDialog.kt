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
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R
import androidx.compose.ui.text.style.TextAlign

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
            Text(stringResource(R.string.permissions_title), color = NavyPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        if (state.allGranted) R.string.permissions_all_granted else R.string.permissions_needed
                    ),
                    color = NavyPrimary
                )
                PermissionRow(stringResource(R.string.permission_usage_access), state.hasUsageAccess, onGrantUsageAccess)
                PermissionRow(stringResource(R.string.permission_overlay), state.canDrawOverlays, onGrantOverlay)
                PermissionRow(stringResource(R.string.permission_notifications), state.hasNotifications, onGrantNotifications)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(if (state.allGranted) R.string.permissions_done else R.string.permissions_later),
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
            Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.permission_granted), tint = SuccessGreen)
            Spacer(Modifier.width(8.dp))
            Text(label, color = NavyPrimary)
        }
    } else {
        Button(
            onClick = onGrant,
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = IceBlue),
            modifier = Modifier.fillMaxWidth()
        ) { Text(label, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
    }
}
