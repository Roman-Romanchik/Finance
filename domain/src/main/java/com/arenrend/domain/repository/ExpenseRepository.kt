package com.arenrend.domain.repository

import com.arenrend.domain.model.Expense
import com.arenrend.domain.model.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(
        startTimestamp: Long,
        endTimestamp: Long,
        categoryId: Long? = null
    ): Flow<List<ExpenseWithCategory>>

    suspend fun getExpenseById(id: Long): Expense?
    suspend fun addExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expenseId: Long)
}
