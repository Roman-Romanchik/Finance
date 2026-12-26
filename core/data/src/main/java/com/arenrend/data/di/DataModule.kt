package com.arenrend.data.di

import com.arenrend.data.repository.CategoryRepositoryImpl
import com.arenrend.data.repository.ExpenseRepositoryImpl
import com.arenrend.data.repository.SettingsRepositoryImpl
import com.arenrend.domain.repository.CategoryRepository
import com.arenrend.domain.repository.ExpenseRepository
import com.arenrend.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    @Singleton
    fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
