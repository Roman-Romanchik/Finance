package com.arenrend.home

import com.arenrend.domain.model.Category
import com.arenrend.domain.model.CategorySpending
import com.arenrend.domain.model.ExpenseWithCategory

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val periodLabel: String = "",
    val totalSpent: Long = 0L,
    val currencySymbol: String = "₽",
    val topCategories: List<CategorySpending> = emptyList(),
    val recentExpenses: List<ExpenseWithCategory> = emptyList(),
    val allCategories: List<Category> = emptyList(),
    val defaultCategoryId: Long? = null
)
