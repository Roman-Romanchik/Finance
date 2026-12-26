package com.arenrend.domain.model

data class PeriodSummary(
    val totalAmount: Long,
    val items: List<CategorySpending>
) {
    companion object {
        val Empty = PeriodSummary(totalAmount = 0L, items = emptyList())
    }
}

data class CategorySpending(
    val category: Category,
    val amount: Long,
    val percentage: Float
)
