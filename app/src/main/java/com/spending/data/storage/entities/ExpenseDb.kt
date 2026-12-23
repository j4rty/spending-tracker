package com.spending.data.storage.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.spending.data.storage.entities.ExpenseDb.Companion.EXPENSE_TABLE_NAME

@Entity(tableName = EXPENSE_TABLE_NAME)
data class ExpenseDb(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Int,
    val categoryId: Long,
    val date: Int,
) {

    companion object {
        const val EXPENSE_TABLE_NAME = "expense_table"
    }
}