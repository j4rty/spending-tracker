package com.spending.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spending.data.settings.SettingsRepository
import com.spending.domain.categories.entities.Category
import com.spending.domain.categories.usecases.AddCategoryUseCase
import com.spending.domain.categories.usecases.DeleteCategoryUseCase
import com.spending.domain.categories.usecases.GetCategoriesUseCase
import com.spending.domain.settings.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val categories: StateFlow<List<Category>> = getCategoriesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currency: StateFlow<Currency> = settingsRepository.currency

    fun setCurrency(currency: Currency) = settingsRepository.setCurrency(currency)

    fun addCategory(name: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(addCategoryUseCase(name) != null)
        }
    }

    fun deleteCategory(category: Category, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(deleteCategoryUseCase(category))
        }
    }
}