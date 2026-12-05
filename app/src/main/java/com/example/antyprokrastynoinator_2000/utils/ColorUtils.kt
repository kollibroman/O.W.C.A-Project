package com.example.antyprokrastynoinator_2000.utils

import androidx.compose.ui.graphics.Color

val FALLBACK_PRIORITY_COLOR = Color(0xFF112A46)

fun String?.toColorOrDefault(default: Color = FALLBACK_PRIORITY_COLOR): Color {
    val hex = this?.trim()
        ?.removePrefix("#")
        ?.removePrefix("0x")
        ?.removePrefix("0X")
        ?.takeIf { it.length == 6 || it.length == 8 }
        ?: return default

    val value = hex.toLongOrNull(16) ?: return default
    return if (hex.length == 6) Color(0xFF000000L or value) else Color(value)
}
