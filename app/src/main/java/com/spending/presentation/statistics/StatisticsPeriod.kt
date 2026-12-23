package com.spending.presentation.statistics

import com.spending.R
import com.spending.domain.expenses.utils.DateUtils
import java.util.Calendar

enum class StatisticsPeriod(
    val labelRes: Int,
    val rangeLabelRes: Int,
) {
    DAY(R.string.period_day, R.string.statistics_period_day),
    WEEK(R.string.period_week, R.string.statistics_period_week),
    MONTH(R.string.period_month, R.string.statistics_period_month),
    YEAR(R.string.period_year, R.string.statistics_period_year);

    fun range(today: Int = DateUtils.today()): Pair<Int, Int> {
        val calendar = Calendar.getInstance().apply {
            isLenient = false
            clear()
            set(today / 10000, (today / 100) % 100 - 1, today % 100)
        }
        return when (this) {
            DAY -> today to today
            WEEK -> {
                val offset = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
                calendar.add(Calendar.DAY_OF_MONTH, -offset)
                val from = calendar.toDateInt()
                calendar.add(Calendar.DAY_OF_MONTH, 6)
                from to calendar.toDateInt()
            }
            MONTH -> {
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH) + 1
                val from = DateUtils.toDate(year, month, 1)
                val end = DateUtils.toDate(year, month, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                from to end
            }
            YEAR -> {
                val year = calendar.get(Calendar.YEAR)
                DateUtils.toDate(year, 1, 1) to DateUtils.toDate(year, 12, 31)
            }
        }
    }

    private fun Calendar.toDateInt(): Int = DateUtils.toDate(
        year = get(Calendar.YEAR),
        month = get(Calendar.MONTH) + 1,
        day = get(Calendar.DAY_OF_MONTH),
    )
}