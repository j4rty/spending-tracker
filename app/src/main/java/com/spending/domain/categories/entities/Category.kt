package com.spending.domain.categories.entities

data class Category(
    val id: Long,
    val name: String,
    val color: Int,
    val isBuiltIn: Boolean = false,
)