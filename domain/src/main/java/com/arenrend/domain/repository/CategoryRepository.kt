package com.arenrend.domain.repository

import com.arenrend.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun getCategoryById(id: Long): Category?
    suspend fun createCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun getExpenseCountByCategory(categoryId: Long): Int
    suspend fun deleteCategory(categoryId: Long)
}
