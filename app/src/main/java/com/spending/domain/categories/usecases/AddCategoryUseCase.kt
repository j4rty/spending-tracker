package com.spending.domain.categories.usecases

import com.spending.data.storage.repo.category.CategoryRepository
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {

    /**
     * Returns the new category id or null when the name is empty or duplicated.
     */
    suspend operator fun invoke(name: String): Long? = repository.addCategory(name)
}