package com.spending.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spending.data.settings.SettingsRepository
import com.spending.domain.expenses.entities.CategoryTotal
import com.spending.domain.expenses.usecases.GetCategoryTotalsUseCase
import com.spending.domain.settings.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getCategoryTotalsUseCase: GetCategoryTotalsUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _period = MutableStateFlow(StatisticsPeriod.DAY)
    val period: StateFlow<StatisticsPeriod> = _period.asStateFlow()

    val currency: StateFlow<Currency> = settingsRepository.currency

    @OptIn(ExperimentalCoroutinesApi::class)
    val totals: StateFlow<List<CategoryTotal>> = _period
        .flatMapLatest { period ->
            val (from, end) = period.range()
            getCategoryTotalsUseCase(from, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectPeriod(period: StatisticsPeriod) {
        _period.value = period
    }
}