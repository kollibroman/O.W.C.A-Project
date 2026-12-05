package com.example.antyprokrastynoinator_2000.ui.theme

import androidx.compose.ui.graphics.Color

val NavyPrimary = Color(0xFF112A46)      // Główny ciemny granat (#112A46)
val NavyContainer = Color(0xFF1B3B5E)    // Nieco jaśniejszy granat na karty/ramki
val IceBlue = Color(0xFFACC8E5)          // Główny jasny błękit (#ACC8E5)
val IceBlueLight = Color(0xFFDCE8F5)     // Bardzo jasny błękit na pola formularza
val ErrorRed = Color(0xFF8B1E3F)         // Wysokokontrastowy bordowy dla błędów/usuwania
val SuccessGreen = Color(0xFF1B6E3A)     // Potwierdzenia (np. nadane uprawnienie)

// Linia "teraz" w kalendarzu. Celowo inna niż kolory priorytetów (bordowy "bardzo ważne"
// to ten sam odcień co ErrorRed, więc czerwona linia znikała na takich zadaniach).
val NowIndicator = Color(0xFFFF6D00)

// Paleta do wyboru przy tworzeniu priorytetu. Jasne kolory dostają automatycznie
// granatowy tekst (readableContentColor), ciemne – biały.
val PriorityPalette = listOf(
    Color(0xFF8B1E3F), Color(0xFFB3261E), Color(0xFFC2410C), Color(0xFFA16207),
    Color(0xFF3F6212), Color(0xFF1B6E3A), Color(0xFF0F766E), Color(0xFF2E6F95),
    Color(0xFF1E4E79), Color(0xFF4338CA), Color(0xFF6B21A8), Color(0xFF9D174D),
    Color(0xFF57534E), Color(0xFF1F2937), Color(0xFFF2C14E), Color(0xFF7DD3C0)
)
