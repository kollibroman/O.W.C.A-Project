package com.example.antyprokrastynoinator_2000.ui.drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.antyprokrastynoinator_2000.model.CalendarViewMode
import com.example.antyprokrastynoinator_2000.ui.theme.ErrorRed
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlue
import com.example.antyprokrastynoinator_2000.ui.theme.IceBlueLight
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import androidx.compose.ui.res.stringResource
import com.example.antyprokrastynoinator_2000.R

enum class AppScreen { CALENDAR, PRIORITIES, WHITELIST }

@Composable
fun AppDrawer(
    currentScreen: AppScreen,
    viewMode: CalendarViewMode,
    permissionsMissing: Boolean,
    onViewModeSelected: (CalendarViewMode) -> Unit,
    onScreenSelected: (AppScreen) -> Unit,
    onPermissionsClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = IceBlueLight,
        drawerContentColor = NavyPrimary
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            HorizontalDivider(color = NavyPrimary.copy(alpha = 0.2f))

            SectionLabel(stringResource(R.string.drawer_section_view))
            val viewIcons = mapOf(
                CalendarViewMode.DAY to Icons.Filled.Today,
                CalendarViewMode.WEEK to Icons.Filled.ViewWeek,
                CalendarViewMode.MONTH to Icons.Filled.CalendarMonth
            )
            CalendarViewMode.entries.forEach { mode ->
                DrawerItem(
                    label = stringResource(mode.labelRes),
                    icon = viewIcons.getValue(mode),
                    selected = currentScreen == AppScreen.CALENDAR && viewMode == mode,
                    onClick = { onViewModeSelected(mode) }
                )
            }

            HorizontalDivider(
                color = NavyPrimary.copy(alpha = 0.2f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            SectionLabel(stringResource(R.string.drawer_section_settings))
            DrawerItem(
                label = stringResource(R.string.drawer_priorities),
                icon = Icons.Filled.Flag,
                selected = currentScreen == AppScreen.PRIORITIES,
                onClick = { onScreenSelected(AppScreen.PRIORITIES) }
            )
            DrawerItem(
                label = stringResource(R.string.drawer_whitelist),
                icon = Icons.Filled.Apps,
                selected = currentScreen == AppScreen.WHITELIST,
                onClick = { onScreenSelected(AppScreen.WHITELIST) }
            )
            DrawerItem(
                label = stringResource(R.string.drawer_permissions),
                icon = Icons.Filled.Security,
                selected = false,
                onClick = onPermissionsClick,
                badge = if (permissionsMissing) {
                    { Badge(containerColor = ErrorRed, contentColor = Color.White) { Text(stringResource(R.string.drawer_permissions_badge)) } }
                } else null
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = NavyPrimary.copy(alpha = 0.75f),
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    badge: (@Composable () -> Unit)? = null
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
        icon = { Icon(icon, contentDescription = null) },
        selected = selected,
        onClick = onClick,
        badge = badge,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = NavyPrimary,
            selectedTextColor = IceBlue,
            selectedIconColor = IceBlue,
            unselectedContainerColor = Color.Transparent,
            unselectedTextColor = NavyPrimary,
            unselectedIconColor = NavyPrimary
        )
    )
}
