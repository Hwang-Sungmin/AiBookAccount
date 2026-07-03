package com.sungmin.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sungmin.ai.data.local.dao.ExpenseDao
import com.sungmin.ai.data.local.entity.ExpenseEntity

@Database(entities = [ExpenseEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
}
