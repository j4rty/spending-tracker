package com.spending.data.storage.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.spending.data.storage.entities.CategoryTotalRow
import com.spending.data.storage.entities.ExpenseDb
import com.spending.data.storage.entities.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query(
        """
        SELECT e.*, c.name AS categoryName, c.color AS categoryColor
        FROM ${ExpenseDb.EXPENSE_TABLE_NAME} e
        INNER JOIN ${com.spending.data.storage.entities.CategoryDb.TABLE_NAME} c
            ON e.categoryId = c.id
        WHERE e.date = :date
        ORDER BY e.id DESC
        """
    )
    fun observeByDate(date: Int): Flow<List<ExpenseWithCategory>>

    @Query(
        """
        SELECT e.*, c.name AS categoryName, c.color AS categoryColor
        FROM ${ExpenseDb.EXPENSE_TABLE_NAME} e
        INNER JOIN ${com.spending.data.storage.entities.CategoryDb.TABLE_NAME} c
            ON e.categoryId = c.id
        WHERE e.id = :id
        """
    )
    suspend fun getById(id: Long): ExpenseWithCategory?

    @Query(
        """
        SELECT c.id AS categoryId, c.name AS categoryName, c.color AS categoryColor,
               SUM(e.amount) AS total
        FROM ${ExpenseDb.EXPENSE_TABLE_NAME} e
        INNER JOIN ${com.spending.data.storage.entities.CategoryDb.TABLE_NAME} c
            ON e.categoryId = c.id
        WHERE e.date BETWEEN :from AND :to
        GROUP BY c.id
        ORDER BY total DESC
        """
    )
    fun observeCategoryTotals(from: Int, to: Int): Flow<List<CategoryTotalRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseDb): Long

    @Update
    suspend fun update(expense: ExpenseDb)

    @Delete
    suspend fun delete(expense: ExpenseDb)
}