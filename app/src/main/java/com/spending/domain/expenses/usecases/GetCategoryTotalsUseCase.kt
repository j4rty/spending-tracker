package com.spending.domain.expenses.usecases

import com.spending.data.storage.repo.expense.ExpenseRepository
import com.spending.domain.expenses.entities.CategoryTotal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoryTotalsUseCase @Inject constructor(
    private val repository: ExpenseRepository,
) {

    operator fun invoke(from: Int, to: Int): Flow<List<CategoryTotal>> =
        repository.observeCategoryTotals(from, to)
}