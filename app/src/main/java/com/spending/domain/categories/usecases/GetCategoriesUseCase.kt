package com.spending.domain.categories.usecases

import com.spending.data.storage.repo.category.CategoryRepository
import com.spending.domain.categories.entities.Category
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {

    operator fun invoke(): Flow<List<Category>> = repository.observeCategories()
}