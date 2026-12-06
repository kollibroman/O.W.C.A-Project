package com.example.antyprokrastynoinator_2000.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.example.antyprokrastynoinator_2000.ui.theme.NavyPrimary
import java.util.Locale

private val FALLBACK_PRIORITY_COLOR = Color(0xFF2E6F95)
private const val READABLE_LUMINANCE_THRESHOLD = 0.22f

// Kolor w bazie zapisany jest jako tekst "0xAARRGGBB". Akceptujemy też "#RRGGBB" / "RRGGBB"
// (bez kanału alfa kolor byłby całkowicie przezroczysty, więc dopełniamy go do FF).
fun parseColorString(value: String?): Color {
    val hex = value?.trim()?.removePrefix("0x")?.removePrefix("0X")?.removePrefix("#") ?: return FALLBACK_PRIORITY_COLOR
    val argb = when (hex.length) {
        6 -> hex.toLongOrNull(16)?.or(0xFF000000L)
        8 -> hex.toLongOrNull(16)
        else -> null
    } ?: return FALLBACK_PRIORITY_COLOR
    return Color(argb)
}

fun Color.toColorString(): String = "0x%08X".format(Locale.ROOT, toArgb())

// Tekst na kolorowym tle: biały na ciemnym, granatowy na jasnym – żeby zawsze był czytelny.
// Próg 0.22 to punkt, w którym kontrast z bielą i z granatem jest mniej więcej równy.
fun readableContentColor(background: Color): Color =
    if (background.luminance() > READABLE_LUMINANCE_THRESHOLD) NavyPrimary else Color.White
