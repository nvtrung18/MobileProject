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

data class ReportUiState(
    val isLoading: Boolean = true,
    val monthlySummary: List<MonthlySummaryResponse> = emptyList(),
    val categoryBreakdown: List<CategoryExpenseResponse> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val error: String? = null
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppDependencies.statisticsRepository

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load(year: Int = LocalDate.now().year) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val now = LocalDate.now()
            val startDate = now.withDayOfMonth(1).toString()
            val endDate   = now.toString()

            val monthlyResult   = repo.getMonthlySummary(year)
            val breakdownResult = repo.getCategoryBreakdown(startDate, endDate)

            val monthly   = monthlyResult.getOrNull() ?: emptyList()
            val breakdown = breakdownResult.getOrNull() ?: emptyList()
            val currentMonth = monthly.find { it.month == now.monthValue }

            _uiState.value = _uiState.value.copy(
                isLoading        = false,
                monthlySummary   = monthly,
                categoryBreakdown = breakdown,
                totalIncome      = currentMonth?.income ?: 0.0,
                totalExpense     = currentMonth?.expense ?: 0.0,
                error            = monthlyResult.exceptionOrNull()?.message
            )
        }
    }
}
