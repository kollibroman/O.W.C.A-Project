package com.example.antyprokrastynoinator_2000.ui.whitelist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.antyprokrastynoinator_2000.monitor.InstalledApp
import com.example.antyprokrastynoinator_2000.monitor.InstalledApps
import com.example.antyprokrastynoinator_2000.ui.common.AppHeader
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R

private const val APP_ICON_SIZE_PX = 96

@Composable
fun WhitelistScreen(
    whitelist: Set<String>,
    onToggle: (packageName: String, allowed: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { InstalledApps.launchable(context) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBlue)
            .padding(16.dp)
    ) {
        AppHeader(
            title = stringResource(R.string.whitelist_title),
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            navigationDescription = stringResource(R.string.action_back),
            onNavigationClick = onBack
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.whitelist_hint),
            color = NavyPrimary,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.whitelist_search), color = NavyPrimary.copy(alpha = 0.6f)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NavyPrimary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = IceBlueLight,
                unfocusedContainerColor = IceBlueLight,
                focusedTextColor = NavyPrimary,
                unfocusedTextColor = NavyPrimary,
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = NavyPrimary.copy(alpha = 0.6f)
            )
        )
        Spacer(Modifier.height(8.dp))

        val loaded = apps
        if (loaded == null) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NavyPrimary)
            }
        } else {
            val filtered = loaded.filter {
                query.isBlank() || it.label.contains(query, ignoreCase = true) ||
                        it.packageName.contains(query, ignoreCase = true)
            }
            // Dozwolone na górze (wg stanu z chwili otwarcia ekranu, żeby wiersz nie skakał po kliknięciu).
            val initialWhitelist = remember(loaded) { whitelist }
            val sorted = filtered.sortedByDescending { it.alwaysAllowed || it.packageName in initialWhitelist }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IceBlueLight),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(sorted, key = { it.packageName }) { app ->
                    AppRow(
                        app = app,
                        checked = app.alwaysAllowed || app.packageName in whitelist,
                        onCheckedChange = { onToggle(app.packageName, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: InstalledApp, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val icon = remember(app.packageName) {
        app.icon?.let { runCatching { it.toBitmap(APP_ICON_SIZE_PX, APP_ICON_SIZE_PX).asImageBitmap() }.getOrNull() }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !app.alwaysAllowed) { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(36.dp))
        } else {
            Spacer(Modifier.size(36.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                app.label,
                color = NavyPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (app.alwaysAllowed) {
                Text(stringResource(R.string.whitelist_always_allowed), color = NavyPrimary.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            enabled = !app.alwaysAllowed,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IceBlue,
                checkedTrackColor = NavyPrimary,
                uncheckedThumbColor = NavyPrimary,
                uncheckedTrackColor = IceBlue,
                uncheckedBorderColor = NavyPrimary,
                disabledCheckedTrackColor = NavyPrimary.copy(alpha = 0.4f),
                disabledCheckedThumbColor = IceBlue
            )
        )
    }
}
