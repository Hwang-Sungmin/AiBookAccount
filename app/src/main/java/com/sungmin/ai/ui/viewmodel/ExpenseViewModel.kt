package com.sungmin.ai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sungmin.ai.data.local.entity.ExpenseEntity
import com.sungmin.ai.data.repository.ExpenseRepository
import com.sungmin.ai.ocr.GroqAnalyzer
import com.sungmin.ai.data.api.model.ParsedReceipt
import com.sungmin.ai.data.local.model.CategorySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val groqAnalyzer: GroqAnalyzer
) : ViewModel() {

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()

    private val _aiResult = MutableStateFlow<ParsedReceipt?>(null)
    val aiResult = _aiResult.asStateFlow()

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.getAllExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categorySummaries: StateFlow<List<CategorySummary>> = repository.getCategorySummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentMonthTotal: StateFlow<Int> = allExpenses.map { expenses ->
        val now = Calendar.getInstance()
        val currentMonth = now.get(Calendar.MONTH)
        val currentYear = now.get(Calendar.YEAR)
        
        expenses.filter { expense ->
            val expenseCal = Calendar.getInstance().apply { timeInMillis = expense.date }
            expenseCal.get(Calendar.MONTH) == currentMonth &&
            expenseCal.get(Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun analyzeWithAI(text: String) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            val result = groqAnalyzer.analyzeReceipt(text)
            _aiResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun clearAIResult() {
        _aiResult.value = null
    }

    suspend fun isDuplicate(merchantName: String, amount: Int): Boolean {
        return repository.checkDuplicate(merchantName, amount, System.currentTimeMillis())
    }

    fun saveExpense(merchantName: String, amount: Int, category: String, uri: String?) {
        viewModelScope.launch {
            val expense = ExpenseEntity(
                date = System.currentTimeMillis(),
                merchantName = merchantName,
                amount = amount,
                category = category,
                receiptImageUri = uri
            )
            repository.insertExpense(expense)
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }
}
