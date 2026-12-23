package com.spending.domain.expenses.usecases

import com.spending.data.storage.repo.expense.ExpenseRepository
import com.spending.domain.expenses.entities.Expense
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {

    suspend operator fun invoke(expense: Expense): Long = repository.addExpense(expense)
}