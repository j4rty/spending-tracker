package com.spending.di

import com.spending.data.settings.SettingsRepository
import com.spending.data.settings.SettingsRepositoryImpl
import com.spending.data.storage.repo.category.CategoryRepository
import com.spending.data.storage.repo.category.CategoryRepositoryImpl
import com.spending.data.storage.repo.expense.ExpenseRepository
import com.spending.data.storage.repo.expense.ExpenseRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    abstract fun bindExpenseRepository(
        impl: ExpenseRepositoryImpl,
    ): ExpenseRepository

    @Binds
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl,
    ): SettingsRepository
}