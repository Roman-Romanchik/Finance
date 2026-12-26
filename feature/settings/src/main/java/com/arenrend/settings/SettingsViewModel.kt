package com.arenrend.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.Category
import com.arenrend.domain.repository.CategoryRepository
import com.arenrend.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val deletePrompt = MutableStateFlow<CategoryDeletePrompt?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.observeSettings(),
        categoryRepository.observeCategories(),
        deletePrompt
    ) { settings, categories, prompt ->
        SettingsUiState(
            isLoading = false,
            currencySymbol = settings.currencySymbol,
            darkTheme = settings.darkTheme,
            firstDayOfMonth = settings.firstDayOfMonth,
            defaultCategoryId = settings.defaultCategoryId,
            categories = categories,
            deletePrompt = prompt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onCurrencyChange(symbol: String) {
        viewModelScope.launch {
            settingsRepository.setCurrencySymbol(symbol)
        }
    }

    fun onDarkThemeChange(isDark: Boolean?) {
        viewModelScope.launch {
            settingsRepository.setDarkTheme(isDark)
        }
    }

    fun onFirstDayOfMonthChange(day: Int) {
        viewModelScope.launch {
            settingsRepository.setFirstDayOfMonth(day)
        }
    }

    fun onDefaultCategoryChange(categoryId: Long?) {
        viewModelScope.launch {
            settingsRepository.setDefaultCategoryId(categoryId)
        }
    }

    fun onCreateCategory(name: String, iconName: String, colorHex: Long) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch {
            categoryRepository.createCategory(
                Category(
                    name = trimmedName,
                    iconName = iconName,
                    colorHex = colorHex,
                    isDefault = false
                )
            )
        }
    }

    fun onRequestDeleteCategory(category: Category) {
        viewModelScope.launch {
            val count = categoryRepository.getExpenseCountByCategory(category.id)
            deletePrompt.value = CategoryDeletePrompt(
                category = category,
                expenseCount = count
            )
        }
    }

    fun onDismissDeleteDialog() {
        deletePrompt.value = null
    }

    fun onConfirmDeleteCategory() {
        val prompt = deletePrompt.value ?: return
        viewModelScope.launch {
            categoryRepository.deleteCategory(prompt.category.id)
            deletePrompt.value = null
        }
    }
}
