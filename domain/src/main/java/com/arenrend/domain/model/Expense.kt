package com.arenrend.domain.model

data class Expense(
    val id: Long = 0L,
    val amount: Long,
    val categoryId: Long,
    val note: String = "",
    val timestamp: Long
)

data class ExpenseWithCategory(
    val expense: Expense,
    val category: Category
)
