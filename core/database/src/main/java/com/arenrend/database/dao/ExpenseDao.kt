package com.arenrend.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.arenrend.database.entity.ExpenseEntity
import com.arenrend.database.entity.ExpenseWithCategoryRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Transaction
    @Query(
        """
        SELECT * FROM expenses
        WHERE timestamp >= :startTimestamp 
          AND timestamp <= :endTimestamp
          AND (:categoryId IS NULL OR category_id = :categoryId)
        ORDER BY timestamp DESC, id DESC
        """
    )
    fun observeExpenses(
        startTimestamp: Long,
        endTimestamp: Long,
        categoryId: Long? = null
    ): Flow<List<ExpenseWithCategoryRelation>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: Long): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpenseById(expenseId: Long)
}
