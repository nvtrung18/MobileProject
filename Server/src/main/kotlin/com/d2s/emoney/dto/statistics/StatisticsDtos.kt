package com.d2s.emoney.dto.statistics

import java.math.BigDecimal

data class DashboardResponse(
    val monthlyBalance: BigDecimal,
    val monthlyIncome: BigDecimal,
    val monthlyExpense: BigDecimal,
    val totalBalance: BigDecimal,
    val activeBudgets: Int,
    val activeGoals: Long
)

data class MonthlySummaryResponse(
    val month: Int,
    val year: Int,
    val income: BigDecimal,
    val expense: BigDecimal,
    val balance: BigDecimal = income - expense
)

data class CategoryExpenseResponse(
    val categoryId: Long,
    val categoryName: String,
    val total: BigDecimal
)
