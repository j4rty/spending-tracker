package com.spending.presentation.utils

import com.spending.domain.settings.Currency

object AmountFormatter {

    fun format(amount: Int): String =
        amount.toString()
            .reversed()
            .chunked(3)
            .joinToString(" ")
            .reversed()

    fun formatWithCurrency(amount: Int, currency: Currency): String =
        "${format(amount)} ${currency.symbol}"
}