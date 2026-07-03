package com.sungmin.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: Long,
    val merchantName: String,
    val amount: Int,
    val category: String,
    val receiptImageUri: String? = null,
    val memo: String? = null
)
