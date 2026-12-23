package com.spending.di

import android.content.Context
import androidx.room.Room.databaseBuilder
import com.spending.data.storage.dao.CategoryDao
import com.spending.data.storage.dao.ExpenseDao
import com.spending.data.storage.database.AppDatabase
import com.spending.data.storage.database.AppDatabase.Companion.DATABASE_NAME
import com.spending.data.storage.database.DefaultCategories
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        databaseBuilder(
            context,
            AppDatabase::class.java,
            DATABASE_NAME,
        )
            .addCallback(DefaultCategories.Seeder())
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides
    @Singleton
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
}