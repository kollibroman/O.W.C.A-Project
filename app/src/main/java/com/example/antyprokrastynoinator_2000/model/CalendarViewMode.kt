package com.example.antyprokrastynoinator_2000.model

enum class CalendarViewMode(val label: String) {
    DAY("Dzień"),
    WEEK("Tydzień"),
    MONTH("Miesiąc");

    companion object {
        fun fromOrdinal(value: Int): CalendarViewMode = entries.getOrElse(value) { DAY }
    }
}
