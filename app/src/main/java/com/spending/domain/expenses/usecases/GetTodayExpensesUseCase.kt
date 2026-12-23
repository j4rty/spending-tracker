package com.spending.domain.expenses.usecases

import com.spending.data.storage.repo.expense.ExpenseRepository
import com.spending.domain.expenses.entities.Expense
import com.spending.domain.expenses.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTodayExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {

    operator fun invoke(): Flow<List<Expense>> =
        repository.observeExpensesByDate(DateUtils.today())
}