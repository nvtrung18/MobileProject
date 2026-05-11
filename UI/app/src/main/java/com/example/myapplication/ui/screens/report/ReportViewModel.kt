package com.example.myapplication.ui.screens.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.CategoryExpenseResponse
import com.example.myapplication.data.network.model.MonthlySummaryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.collections.emptyList

data class ReportUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: Int = 1, // 0: Week, 1: Month, 2: Year
    val monthlySummary: List<MonthlySummaryResponse> = emptyList(),
    val categoryBreakdown: List<CategoryExpenseResponse> = emptyList(),
    val trendData: List<Float> = emptyList(),
    val trendLabels: List<String> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val error: String? = null
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepo = AppDependencies.statisticsRepository
    private val txRepo = AppDependencies.transactionRepository

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    init { load(1) }

    fun setPeriod(index: Int) {
        _uiState.value = _uiState.value.copy(selectedPeriod = index)
        load(index)
    }

    fun load(periodIndex: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val now = LocalDate.now()
            val startDate: String
            val endDate = now.toString()

            when (periodIndex) {
                0 -> startDate = now.minusDays(6).toString() // Last 7 days
                1 -> startDate = now.withDayOfMonth(1).toString() // Current month
                else -> startDate = now.withDayOfYear(1).toString() // Current year
            }

            // Fetch parallelly
            val monthlyResult   = statsRepo.getMonthlySummary(now.year)
            val breakdownResult = statsRepo.getCategoryBreakdown(startDate, endDate)
            val txResult        = txRepo.list(startDate = startDate, endDate = endDate, size = 100)

            val monthly   = monthlyResult.getOrNull() ?: emptyList()
            val breakdown = breakdownResult.getOrNull() ?: emptyList()
            val txPage    = txResult.getOrNull()
            val transactions: List<com.example.myapplication.data.network.model.TransactionResponse> = txPage?.content ?: emptyList()

            // Calculate trends
            val trendLabels = mutableListOf<String>()
            val trendValues = mutableListOf<Float>()

            if (periodIndex == 0) { // Week
                for (i in 6 downTo 0) {
                    val date = now.minusDays(i.toLong())
                    trendLabels.add(date.dayOfMonth.toString())
                    val dayTotal = transactions.filter { it.transactionDate == date.toString() && it.type == "EXPENSE" }.sumOf { it.amount }
                    trendValues.add(dayTotal.toFloat())
                }
            } else if (periodIndex == 1) { // Month (group by 5-day intervals for cleaner chart)
                val daysInMonth = now.lengthOfMonth()
                for (d in 1..daysInMonth step 5) {
                    val label = d.toString()
                    trendLabels.add(label)
                    val rangeTotal = transactions.filter {
                        val txDate = LocalDate.parse(it.transactionDate)
                        txDate.dayOfMonth in d..(d + 4) && it.type == "EXPENSE"
                    }.sumOf { it.amount }
                    trendValues.add(rangeTotal.toFloat())
                }
            } else { // Year
                val months = 1..12
                for (m in months) {
                    trendLabels.add(m.toString())
                    val monthData = monthly.find { it.month == m }
                    trendValues.add((monthData?.expense ?: 0.0).toFloat())
                }
            }

            // Normalize trend values (0f to 1f)
            val maxVal = trendValues.maxOrNull() ?: 1f
            val normalizedTrend = trendValues.map { if (maxVal > 0) it / maxVal else 0.05f }

            val currentMonth = monthly.find { it.month == now.monthValue }
            val displayIncome = if (periodIndex == 2) monthly.sumOf { it.income } else transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
            val displayExpense = if (periodIndex == 2) monthly.sumOf { it.expense } else transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }

            _uiState.value = _uiState.value.copy(
                isLoading        = false,
                monthlySummary   = monthly,
                categoryBreakdown = breakdown,
                trendData        = normalizedTrend,
                trendLabels      = trendLabels,
                totalIncome      = displayIncome,
                totalExpense     = displayExpense,
                error            = monthlyResult.exceptionOrNull()?.message ?: txResult.exceptionOrNull()?.message
            )
        }
    }
}
