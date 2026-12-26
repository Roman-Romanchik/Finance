package com.arenrend.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.model.Expense
import com.arenrend.domain.model.ExpenseWithCategory
import com.arenrend.domain.repository.CategoryRepository
import com.arenrend.domain.repository.ExpenseRepository
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.transactions.util.TransactionsDateHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val monthOffset = MutableStateFlow(0)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val editingExpense = MutableStateFlow<ExpenseWithCategory?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<TransactionsUiState> = combine(
        settingsRepository.observeSettings(),
        monthOffset,
        selectedCategoryId
    ) { settings, offset, categoryId ->
        Triple(settings, offset, categoryId)
    }.flatMapLatest { [settings, offset, categoryId] ->
        val period = TransactionsDateHelper.getPeriod(
            firstDayOfMonth = settings.firstDayOfMonth,
            monthOffset = offset
        )

        combine(
            expenseRepository.observeExpenses(
                startTimestamp = period.startTimestamp,
                endTimestamp = period.endTimestamp,
                categoryId = categoryId
            ),
            categoryRepository.observeCategories(),
            editingExpense
        ) { expenses, categories, currentEditing ->
            val grouped = expenses
                .groupBy { TransactionsDateHelper.toLocalDate(it.expense.timestamp) }
                .map { [date, dayItems] ->
                    DayExpensesGroup(
                        date = date,
                        title = TransactionsDateHelper.formatDayHeader(date),
                        dayTotal = dayItems.sumOf { it.expense.amount },
                        items = dayItems
                    )
                }

            TransactionsUiState(
                isLoading = false,
                periodLabel = period.formattedRange,
                canGoNextPeriod = offset < 0,
                totalFilteredAmount = expenses.sumOf { it.expense.amount },
                currencySymbol = settings.currencySymbol,
                categories = categories,
                selectedCategoryId = categoryId,
                groupedExpenses = grouped,
                editingExpense = currentEditing
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun onPreviousPeriod() {
        monthOffset.value -= 1
    }

    fun onNextPeriod() {
        if (monthOffset.value < 0) {
            monthOffset.value += 1
        }
    }

    fun onSelectCategory(categoryId: Long?) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }

    fun onOpenEdit(item: ExpenseWithCategory) {
        editingExpense.value = item
    }

    fun onDismissEdit() {
        editingExpense.value = null
    }

    fun onUpdateExpense(expense: Expense) {
        if (expense.amount <= 0L) return
        viewModelScope.launch {
            expenseRepository.updateExpense(expense)
            editingExpense.value = null
        }
    }

    fun onDeleteExpense(expenseId: Long) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expenseId)
            editingExpense.value = null
        }
    }
}
