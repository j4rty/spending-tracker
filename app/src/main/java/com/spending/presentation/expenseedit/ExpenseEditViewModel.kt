package com.spending.presentation.expenseedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spending.data.settings.SettingsRepository
import com.spending.domain.categories.entities.Category
import com.spending.domain.categories.usecases.GetCategoriesUseCase
import com.spending.domain.expenses.entities.Expense
import com.spending.domain.expenses.usecases.AddExpenseUseCase
import com.spending.domain.expenses.usecases.DeleteExpenseUseCase
import com.spending.domain.expenses.usecases.GetExpenseUseCase
import com.spending.domain.expenses.usecases.UpdateExpenseUseCase
import com.spending.domain.settings.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseEditViewModel @Inject constructor(
    private val getExpenseUseCase: GetExpenseUseCase,
    getCategoriesUseCase: GetCategoriesUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _expense = MutableStateFlow<Expense?>(null)
    val expense: StateFlow<Expense?> = _expense.asStateFlow()

    val categories: StateFlow<List<Category>> = getCategoriesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currency: StateFlow<Currency> = settingsRepository.currency

    fun loadExpense(id: Long) {
        viewModelScope.launch {
            _expense.value = getExpenseUseCase(id)
        }
    }

    fun saveExpense(expense: Expense, isEditMode: Boolean, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (isEditMode) {
                updateExpenseUseCase(expense)
            } else {
                addExpenseUseCase(expense)
            }
            onComplete()
        }
    }

    fun deleteExpense(expense: Expense, onComplete: () -> Unit) {
        viewModelScope.launch {
            deleteExpenseUseCase(expense)
            onComplete()
        }
    }
}