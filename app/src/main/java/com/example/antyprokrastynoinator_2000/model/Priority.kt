package com.example.antyprokrastynoinator_2000.model

import androidx.compose.ui.graphics.Color

// level: kolejność ważności – im mniejsza wartość, tym ważniejszy priorytet.
// alarmOn: czy w trakcie zadania z tym priorytetem blokować inne aplikacje.
data class Priority(
    val id: Int,
    val name: String,
    val color: Color,
    val alarmOn: Boolean = true,
    val level: Int = id
)
