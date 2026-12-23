package com.spending.domain.expenses.entities

data class CategoryTotal(
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Int,
    val total: Int,
)