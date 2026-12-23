package com.spending.data.storage.entities

import androidx.room.Embedded

data class ExpenseWithCategory(
    @Embedded
    val expense: ExpenseDb,
    val categoryName: String,
    val categoryColor: Int,
)