package com.arenrend.data.repository

import com.arenrend.data.mapper.toDomain
import com.arenrend.data.mapper.toEntity
import com.arenrend.database.dao.ExpenseDao
import com.arenrend.domain.model.Expense
import com.arenrend.domain.model.ExpenseWithCategory
import com.arenrend.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    override fun observeExpenses(
        startTimestamp: Long,
        endTimestamp: Long,
        categoryId: Long?
    ): Flow<List<ExpenseWithCategory>> {
        return expenseDao.observeExpenses(
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            categoryId = categoryId
        ).map { relations ->
            relations.map { it.toDomain() }
        }
    }

    override suspend fun getExpenseById(id: Long): Expense? {
        return expenseDao.getExpenseById(id)?.toDomain()
    }

    override suspend fun addExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense.toEntity())
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense.toEntity())
    }

    override suspend fun deleteExpense(expenseId: Long) {
        expenseDao.deleteExpenseById(expenseId)
    }
}
