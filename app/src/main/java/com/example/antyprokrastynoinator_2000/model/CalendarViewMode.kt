package com.example.antyprokrastynoinator_2000.model

import androidx.annotation.StringRes
import com.example.antyprokrastynoinator_2000.R

enum class CalendarViewMode(@param:StringRes val labelRes: Int) {
    DAY(R.string.view_mode_day),
    WEEK(R.string.view_mode_week),
    MONTH(R.string.view_mode_month);

    companion object {
        fun fromOrdinal(value: Int): CalendarViewMode = entries.getOrElse(value) { DAY }
    }
}
