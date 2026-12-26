package com.arenrend.data.mapper

import com.arenrend.database.entity.ExpenseEntity
import com.arenrend.database.entity.ExpenseWithCategoryRelation
import com.arenrend.domain.model.Expense
import com.arenrend.domain.model.ExpenseWithCategory

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    amount = amount,
    categoryId = categoryId,
    note = note,
    timestamp = timestamp
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    amount = amount,
    categoryId = categoryId,
    note = note,
    timestamp = timestamp
)

fun ExpenseWithCategoryRelation.toDomain(): ExpenseWithCategory = ExpenseWithCategory(
    expense = expense.toDomain(),
    category = category.toDomain()
)
