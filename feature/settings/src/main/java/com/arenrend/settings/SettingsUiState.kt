package com.arenrend.settings

import com.arenrend.domain.model.Category

data class CategoryDeletePrompt(
    val category: Category,
    val expenseCount: Int
)

data class SettingsUiState(
    val isLoading: Boolean = true,
    val currencySymbol: String = "₽",
    val darkTheme: Boolean? = null,
    val firstDayOfMonth: Int = 1,
    val defaultCategoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val deletePrompt: CategoryDeletePrompt? = null
)
