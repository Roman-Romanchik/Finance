package com.arenrend.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.Expense
import com.arenrend.domain.repository.CategoryRepository
import com.arenrend.domain.repository.ExpenseRepository
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.usecase.GetPeriodSummaryUseCase
import com.arenrend.home.util.FinancialPeriodHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    settingsRepository: SettingsRepository,
    private val getPeriodSummaryUseCase: GetPeriodSummaryUseCase
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)
    private val isRefreshing = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.observeSettings(),
        refreshTrigger
    ) { settings, _ ->
        settings
    }.flatMapLatest { settings ->
        val period = FinancialPeriodHelper.getCurrentPeriod(settings.firstDayOfMonth)

        combine(
            getPeriodSummaryUseCase(period.startTimestamp, period.endTimestamp),
            expenseRepository.observeExpenses(period.startTimestamp, period.endTimestamp),
            categoryRepository.observeCategories(),
            isRefreshing
        ) { summary, expenses, categories, refreshing ->
            HomeUiState(
                isLoading = false,
                isRefreshing = refreshing,
                periodLabel = period.formattedRange,
                totalSpent = summary.totalAmount,
                currencySymbol = settings.currencySymbol,
                topCategories = summary.items.take(4),
                recentExpenses = expenses.take(7),
                allCategories = categories,
                defaultCategoryId = settings.defaultCategoryId
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            refreshTrigger.value += 1
            delay(300.milliseconds)
            isRefreshing.value = false
        }
    }

    fun onAddExpense(amount: Long, categoryId: Long, note: String) {
        if (amount <= 0L) return
        viewModelScope.launch {
            expenseRepository.addExpense(
                Expense(
                    amount = amount,
                    categoryId = categoryId,
                    note = note.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
