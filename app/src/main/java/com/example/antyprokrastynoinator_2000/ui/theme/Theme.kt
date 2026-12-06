package com.example.antyprokrastynoinator_2000.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = IceBlue,
    secondary = NavyContainer,
    onSecondary = IceBlue,
    background = IceBlue,
    onBackground = NavyPrimary,
    surface = IceBlueLight,
    onSurface = NavyPrimary,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun Antyprokrastynoinator_2000Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}