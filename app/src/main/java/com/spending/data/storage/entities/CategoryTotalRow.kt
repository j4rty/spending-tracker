package com.spending.data.storage.entities

data class CategoryTotalRow(
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Int,
    val total: Int,
)