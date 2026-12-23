package com.spending.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spending.data.settings.SettingsRepository
import com.spending.domain.expenses.entities.Expense
import com.spending.domain.expenses.usecases.DeleteExpenseUseCase
import com.spending.domain.expenses.usecases.GetTodayExpensesUseCase
import com.spending.domain.settings.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    getTodayExpensesUseCase: GetTodayExpensesUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = getTodayExpensesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spentToday: StateFlow<Int> = expenses
        .map { expenses -> expenses.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currency: StateFlow<Currency> = settingsRepository.currency

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            deleteExpenseUseCase(expense)
        }
    }
}
