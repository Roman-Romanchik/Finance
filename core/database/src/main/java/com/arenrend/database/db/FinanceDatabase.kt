package com.arenrend.database.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.arenrend.database.dao.CategoryDao
import com.arenrend.database.dao.ExpenseDao
import com.arenrend.database.entity.CategoryEntity
import com.arenrend.database.entity.ExpenseEntity

@Database(
    entities = [
        CategoryEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        const val DATABASE_NAME = "finance_app.db"
    }
}
