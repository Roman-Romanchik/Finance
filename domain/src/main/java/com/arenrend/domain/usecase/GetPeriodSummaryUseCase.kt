package com.arenrend.domain.usecase

import com.arenrend.domain.model.CategorySpending
import com.arenrend.domain.model.PeriodSummary
import com.arenrend.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetPeriodSummaryUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {
    operator fun invoke(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<PeriodSummary> {
        return expenseRepository.observeExpenses(
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp
        ).map { expenses ->
            if (expenses.isEmpty()) {
                return@map PeriodSummary.Empty
            }

            val totalAmount = expenses.sumOf { it.expense.amount }

            val items = expenses
                .groupBy { it.category }
                .map { [category, categoryExpenses] ->
                    val categoryAmount = categoryExpenses.sumOf { it.expense.amount }
                    val percentage = if (totalAmount > 0L) {
                        (categoryAmount.toFloat() / totalAmount.toFloat()) * 100f
                    } else {
                        0f
                    }
                    CategorySpending(
                        category = category,
                        amount = categoryAmount,
                        percentage = percentage
                    )
                }
                .sortedByDescending { it.amount }

            PeriodSummary(
                totalAmount = totalAmount,
                items = items
            )
        }
    }
}
