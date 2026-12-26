package com.arenrend.data.repository

import com.arenrend.data.mapper.toDomain
import com.arenrend.data.mapper.toEntity
import com.arenrend.database.dao.CategoryDao
import com.arenrend.datastore.UserPreferencesDataSource
import com.arenrend.domain.model.Category
import com.arenrend.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val preferencesDataSource: UserPreferencesDataSource
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> {
        return categoryDao.observeCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }

    override suspend fun createCategory(category: Category): Long {
        return categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    override suspend fun getExpenseCountByCategory(categoryId: Long): Int {
        return categoryDao.getExpenseCountByCategory(categoryId)
    }

    override suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteCategoryById(categoryId)
        val currentSettings = preferencesDataSource.userSettings.first()
        if (currentSettings.defaultCategoryId == categoryId) {
            preferencesDataSource.setDefaultCategoryId(null)
        }
    }
}
