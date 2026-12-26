package com.arenrend.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ExpenseWithCategoryRelation(
    @Embedded
    val expense: ExpenseEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity
)
