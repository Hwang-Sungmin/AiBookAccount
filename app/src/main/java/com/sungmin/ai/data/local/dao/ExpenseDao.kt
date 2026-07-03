package com.sungmin.ai.data.local.dao

import androidx.room.*
import com.sungmin.ai.data.local.entity.ExpenseEntity
import com.sungmin.ai.data.local.model.CategorySummary
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)
    
    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("SELECT COUNT(*) FROM expenses WHERE merchantName = :merchantName AND amount = :amount AND date BETWEEN :startTime AND :endTime")
    suspend fun countDuplicateExpenses(merchantName: String, amount: Int, startTime: Long, endTime: Long): Int

    @Query("SELECT category, SUM(amount) as total FROM expenses GROUP BY category ORDER BY total DESC")
    fun getCategorySummaries(): Flow<List<CategorySummary>>
}
