package com.example.antyprokrastynoinator_2000.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary

private val FallbackPriorityColor = Color(0xFF2E6F95)

// Kolor w bazie zapisany jest jako tekst "0xAARRGGBB". Akceptujemy też "#RRGGBB" / "RRGGBB"
// (bez kanału alfa kolor byłby całkowicie przezroczysty, więc dopełniamy go do FF).
fun parseColorString(value: String?): Color {
    val hex = value?.trim()?.removePrefix("0x")?.removePrefix("0X")?.removePrefix("#") ?: return FallbackPriorityColor
    val argb = when (hex.length) {
        6 -> hex.toLongOrNull(16)?.or(0xFF000000L)
        8 -> hex.toLongOrNull(16)
        else -> null
    } ?: return FallbackPriorityColor
    return Color(argb)
}

fun Color.toColorString(): String = "0x%08X".format(toArgb())

// Tekst na kolorowym tle: biały na ciemnym, granatowy na jasnym – żeby zawsze był czytelny.
// Próg 0.22 to punkt, w którym kontrast z bielą i z granatem jest mniej więcej równy.
fun readableContentColor(background: Color): Color =
    if (background.luminance() > 0.22f) NavyPrimary else Color.White
