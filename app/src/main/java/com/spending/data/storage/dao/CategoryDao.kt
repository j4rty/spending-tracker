package com.spending.data.storage.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.spending.data.storage.entities.CategoryDb
import com.spending.data.storage.entities.ExpenseDb
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM ${CategoryDb.TABLE_NAME} ORDER BY isBuiltIn DESC, id ASC")
    fun observeAll(): Flow<List<CategoryDb>>

    @Query("SELECT COUNT(*) FROM ${CategoryDb.TABLE_NAME}")
    suspend fun count(): Int

    @Query("SELECT * FROM ${CategoryDb.TABLE_NAME} WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): CategoryDb?

    @Query("SELECT COUNT(*) FROM ${ExpenseDb.EXPENSE_TABLE_NAME} WHERE categoryId = :categoryId")
    suspend fun countExpenses(categoryId: Long): Int

    @Insert
    suspend fun insert(category: CategoryDb): Long

    @Delete
    suspend fun delete(category: CategoryDb)
}