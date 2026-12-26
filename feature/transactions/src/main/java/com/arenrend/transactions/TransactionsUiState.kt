package com.arenrend.transactions

import com.arenrend.domain.model.Category
import com.arenrend.domain.model.ExpenseWithCategory
import java.time.LocalDate

data class DayExpensesGroup(
    val date: LocalDate,
    val title: String,
    val dayTotal: Long,
    val items: List<ExpenseWithCategory>
)

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val periodLabel: String = "",
    val canGoNextPeriod: Boolean = false,
    val totalFilteredAmount: Long = 0L,
    val currencySymbol: String = "₽",
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val groupedExpenses: List<DayExpensesGroup> = emptyList(),
    val editingExpense: ExpenseWithCategory? = null
)
