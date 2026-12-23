package com.spending.data.storage.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = CategoryDb.TABLE_NAME)
data class CategoryDb(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Int,
    val isBuiltIn: Boolean = false,
) {

    companion object {
        const val TABLE_NAME = "category_table"
    }
}