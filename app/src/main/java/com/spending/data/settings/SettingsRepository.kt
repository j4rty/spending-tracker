package com.spending.data.settings

import android.content.Context
import com.spending.domain.settings.Currency
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface SettingsRepository {

    val currency: StateFlow<Currency>

    fun setCurrency(currency: Currency)
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow(readCurrency())

    override val currency: StateFlow<Currency> = _currency.asStateFlow()

    override fun setCurrency(currency: Currency) {
        preferences.edit().putString(KEY_CURRENCY, currency.name).apply()
        _currency.value = currency
    }

    private fun readCurrency(): Currency {
        val stored = preferences.getString(KEY_CURRENCY, null)
        return Currency.entries.firstOrNull { it.name == stored } ?: Currency.BYN
    }

    companion object {
        private const val PREFERENCES_NAME = "settings"
        private const val KEY_CURRENCY = "currency"
    }
}