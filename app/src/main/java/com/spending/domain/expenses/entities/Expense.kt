package com.spending.domain.expenses.entities

import com.spending.domain.categories.entities.Category

data class Expense(
    val id: Long = 0,
    val name: String,
    val amount: Int,
    val category: Category,
    val date: Int,
)