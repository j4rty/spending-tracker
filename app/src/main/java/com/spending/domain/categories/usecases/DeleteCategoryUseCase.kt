package com.spending.domain.categories.usecases

import com.spending.data.storage.repo.category.CategoryRepository
import com.spending.domain.categories.entities.Category
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {

    /**
     * Returns false when the category is built-in or still has expenses.
     */
    suspend operator fun invoke(category: Category): Boolean = repository.deleteCategory(category)
}