package com.spending.data.storage.mappers.expense

import com.spending.data.storage.entities.CategoryTotalRow
import com.spending.data.storage.entities.ExpenseDb
import com.spending.data.storage.entities.ExpenseWithCategory
import com.spending.domain.categories.entities.Category
import com.spending.domain.expenses.entities.CategoryTotal
import com.spending.domain.expenses.entities.Expense

fun Expense.toDb(): ExpenseDb = ExpenseDb(
    id = id,
    name = name,
    amount = amount,
    categoryId = category.id,
    date = date,
)

fun ExpenseWithCategory.toDomain(): Expense = Expense(
    id = expense.id,
    name = expense.name,
    amount = expense.amount,
    category = Category(
        id = expense.categoryId,
        name = categoryName,
        color = categoryColor,
    ),
    date = expense.date,
)

fun CategoryTotalRow.toDomain(): CategoryTotal = CategoryTotal(
    categoryId = categoryId,
    categoryName = categoryName,
    categoryColor = categoryColor,
    total = total,
)
