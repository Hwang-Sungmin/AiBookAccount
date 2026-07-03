package com.sungmin.ai.data.repository

import com.sungmin.ai.data.local.dao.ExpenseDao
import com.sungmin.ai.data.local.entity.ExpenseEntity
import com.sungmin.ai.data.local.model.CategorySummary
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao
) {
    fun getAllExpenses(): Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    fun getCategorySummaries(): Flow<List<CategorySummary>> = expenseDao.getCategorySummaries()

    suspend fun insertExpense(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun checkDuplicate(merchantName: String, amount: Int, timestamp: Long): Boolean {
        // 같은 날짜 범위 (해당 일의 00:00:00 ~ 23:59:59)
        val calendar = Calendar.getInstance().apply { 
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        val endTime = startTime + (24 * 60 * 60 * 1000) - 1
        
        return expenseDao.countDuplicateExpenses(merchantName, amount, startTime, endTime) > 0
    }
}
