package com.spending.domain.expenses.utils

import java.util.Calendar
import java.util.Locale

object DateUtils {

    fun today(): Int {
        val calendar = Calendar.getInstance()
        return toDate(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun toDate(year: Int, month: Int, day: Int): Int = year * 10000 + month * 100 + day

    fun formatDate(date: Int): String {
        val day = date % 100
        val month = (date / 100) % 100
        val year = date / 10000
        return String.format(Locale.ROOT, "%02d.%02d.%04d", day, month, year)
    }
}