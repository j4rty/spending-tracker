package com.spending.data.storage.repo.category

import com.spending.data.storage.dao.CategoryDao
import com.spending.data.storage.entities.CategoryDb
import com.spending.domain.categories.entities.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface CategoryRepository {

    fun observeCategories(): Flow<List<Category>>

    /**
     * Returns id of the created category or null if the name is empty or already taken.
     */
    suspend fun addCategory(name: String): Long?


    suspend fun deleteCategory(category: Category): Boolean
}

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    private val customPalette = intArrayOf(
        0xFFF97BC3.toInt(),
        0xFF3E8BFF.toInt(),
        0xFFE9F224.toInt(),
        0xFF4AE883.toInt(),
        0xFFFF9F45.toInt(),
        0xFFC77DFF.toInt(),
        0xFFFF6B6B.toInt(),
        0xFF45E0E8.toInt(),
    )

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { categories ->
            categories.map { category ->
                Category(
                    id = category.id,
                    name = category.name,
                    color = category.color,
                    isBuiltIn = category.isBuiltIn,
                )
            }
        }

    override suspend fun addCategory(name: String): Long? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        if (categoryDao.findByName(trimmed) != null) return null

        val color = customPalette[categoryDao.count() % customPalette.size]
        return categoryDao.insert(
            CategoryDb(name = trimmed, color = color, isBuiltIn = false)
        )
    }

    override suspend fun deleteCategory(category: Category): Boolean {
        if (category.isBuiltIn) return false
        if (categoryDao.countExpenses(category.id) > 0) return false
        categoryDao.delete(
            CategoryDb(
                id = category.id,
                name = category.name,
                color = category.color,
                isBuiltIn = category.isBuiltIn,
            )
        )
        return true
    }
}