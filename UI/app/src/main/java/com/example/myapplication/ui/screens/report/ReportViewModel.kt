package com.example.myapplication.ui.screens.report

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.CategoryEntity
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.ui.components.CategoryInfo
import com.example.myapplication.ui.theme.CatOther
import kotlinx.coroutines.flow.*
import java.util.*

data class ReportData(
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val balance: Long = 0,
    val categoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val dailySpending: List<Float> = List(7) { 0f } // For simplicity, last 7 days or current week
)

data class CategoryBreakdownItem(
    val category: CategoryInfo,
    val amount: Long,
    val percentage: Float
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val transactionDao = db.transactionDao()

    private val _selectedPeriod = MutableStateFlow(1) // 0: Tuần, 1: Tháng, 2: Năm
    val selectedPeriod = _selectedPeriod.asStateFlow()

    val reportData: StateFlow<ReportData> = combine(
        transactionDao.getAllTransactions(),
        transactionDao.getAllCategories(),
        _selectedPeriod
    ) { transactions, categories, period ->
        calculateReport(transactions, categories, period)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportData())

    fun selectPeriod(index: Int) {
        _selectedPeriod.value = index
    }

    private fun calculateReport(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        period: Int
    ): ReportData {
        val now = Calendar.getInstance()
        val filteredTransactions = transactions.filter { t ->
            val transDate = Calendar.getInstance().apply { timeInMillis = t.dateMillis }
            when (period) {
                0 -> { // Tuần này
                    transDate.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR) &&
                            transDate.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                }
                1 -> { // Tháng này
                    transDate.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                            transDate.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                }
                2 -> { // Năm này
                    transDate.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                }
                else -> true
            }
        }

        val totalIncome = filteredTransactions.filter { !it.isExpense }.sumOf { it.amount }
        val totalExpense = filteredTransactions.filter { it.isExpense }.sumOf { it.amount }

        // Category breakdown for expenses
        val expenseTransactions = filteredTransactions.filter { it.isExpense }
        val breakdown = expenseTransactions
            .groupBy { it.categoryId }
            .map { (catId, transList) ->
                val categoryEntity = categories.find { it.id == catId }
                val amount = transList.sumOf { it.amount }
                val percentage = if (totalExpense > 0) amount.toFloat() / totalExpense else 0f
                
                CategoryBreakdownItem(
                    category = CategoryInfo(
                        id = categoryEntity?.id ?: catId,
                        name = categoryEntity?.name ?: "Khác",
                        emoji = categoryEntity?.emoji ?: "📌",
                        color = categoryEntity?.let { Color(it.colorValue) } ?: CatOther,
                        isExpense = true
                    ),
                    amount = amount,
                    percentage = percentage
                )
            }.sortedByDescending { it.amount }

        // Daily spending for the chart (simplified: last 7 days)
        val dailyValues = FloatArray(7) { 0f }
        val calendar = Calendar.getInstance()
        for (i in 0..6) {
            val date = Calendar.getInstance().apply { 
                add(Calendar.DAY_OF_YEAR, - (6 - i)) 
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val nextDate = Calendar.getInstance().apply { 
                time = date.time
                add(Calendar.DAY_OF_YEAR, 1)
            }
            
            val daySpent = transactions
                .filter { it.isExpense && it.dateMillis >= date.timeInMillis && it.dateMillis < nextDate.timeInMillis }
                .sumOf { it.amount }
            
            dailyValues[i] = daySpent.toFloat()
        }
        
        // Normalize daily values for the bar chart (max = 1.0f)
        val maxSpent = dailyValues.maxOrNull() ?: 1f
        val normalizedDaily = dailyValues.map { if (maxSpent > 0) it / maxSpent else 0f }

        return ReportData(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            categoryBreakdown = breakdown,
            dailySpending = normalizedDaily
        )
    }
}
