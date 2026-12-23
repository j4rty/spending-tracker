package com.spending.data.storage.repo.expense

import com.spending.data.storage.dao.ExpenseDao
import com.spending.data.storage.mappers.expense.toDb
import com.spending.data.storage.mappers.expense.toDomain
import com.spending.domain.expenses.entities.CategoryTotal
import com.spending.domain.expenses.entities.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface ExpenseRepository {

    fun observeExpensesByDate(date: Int): Flow<List<Expense>>

    fun observeCategoryTotals(from: Int, to: Int): Flow<List<CategoryTotal>>

    suspend fun getExpense(id: Long): Expense?

    suspend fun addExpense(expense: Expense): Long

    suspend fun updateExpense(expense: Expense)

    suspend fun deleteExpense(expense: Expense)
}

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {

    override fun observeExpensesByDate(date: Int): Flow<List<Expense>> =
        expenseDao.observeByDate(date).map { expenses ->
            expenses.map { it.toDomain() }
        }

    override fun observeCategoryTotals(from: Int, to: Int): Flow<List<CategoryTotal>> =
        expenseDao.observeCategoryTotals(from, to).map { rows ->
            rows.map { it.toDomain() }
        }

    override suspend fun getExpense(id: Long): Expense? =
        expenseDao.getById(id)?.toDomain()

    override suspend fun addExpense(expense: Expense): Long =
        expenseDao.insert(expense.toDb())

    override suspend fun updateExpense(expense: Expense) =
        expenseDao.update(expense.toDb())

    override suspend fun deleteExpense(expense: Expense) =
        expenseDao.delete(expense.toDb())
}
