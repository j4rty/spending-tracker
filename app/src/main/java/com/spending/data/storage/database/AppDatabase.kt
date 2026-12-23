package com.spending.data.storage.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.spending.data.storage.dao.CategoryDao
import com.spending.data.storage.dao.ExpenseDao
import com.spending.data.storage.entities.CategoryDb
import com.spending.data.storage.entities.ExpenseDb

@Database(
    entities = [ExpenseDb::class, CategoryDb::class],
    version = 5,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao

    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DATABASE_NAME = "expenses.db"
    }
}