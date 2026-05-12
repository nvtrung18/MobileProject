package com.d2s.emoney.service

import com.d2s.emoney.dto.statistics.*
import com.d2s.emoney.repository.BudgetRepository
import com.d2s.emoney.repository.SavingsGoalRepository
import com.d2s.emoney.repository.TransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class StatisticsService(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val savingsGoalRepository: SavingsGoalRepository
) {
    fun getDashboard(userId: Long): DashboardResponse {
        val now = LocalDate.now()
        val start = now.withDayOfMonth(1)
        val end = now.withDayOfMonth(now.lengthOfMonth())
        val income = transactionRepository.sumByTypeAndPeriod(userId, "INCOME", start, end)
        val expense = transactionRepository.sumByTypeAndPeriod(userId, "EXPENSE", start, end)
        val budgets = budgetRepository.findAllByUserIdAndMonthAndYear(
            userId, now.monthValue.toShort(), now.year.toShort()
        )
        val activeGoals = savingsGoalRepository.countByUserIdAndIsCompletedFalse(userId)
        val totalIncome = transactionRepository.sumByType(userId, "INCOME")
        val totalExpense = transactionRepository.sumByType(userId, "EXPENSE")
        
        return DashboardResponse(
            monthlyBalance = income - expense,
            monthlyIncome = income,
            monthlyExpense = expense,
            totalBalance = totalIncome - totalExpense,
            activeBudgets = budgets.size,
            activeGoals = activeGoals
        )
    }

    fun getMonthlySummary(userId: Long, year: Int): List<MonthlySummaryResponse> =
        (1..12).map { month ->
            val start = LocalDate.of(year, month, 1)
            val end = start.withDayOfMonth(start.lengthOfMonth())
            val income = transactionRepository.sumByTypeAndPeriod(userId, "INCOME", start, end)
            val expense = transactionRepository.sumByTypeAndPeriod(userId, "EXPENSE", start, end)
            MonthlySummaryResponse(month = month, year = year, income = income, expense = expense)
        }

    fun getCategoryBreakdown(userId: Long, startDate: LocalDate, endDate: LocalDate): List<CategoryExpenseResponse> =
        transactionRepository.sumExpenseByCategory(userId, startDate, endDate)
            .map { CategoryExpenseResponse(it.categoryId, it.categoryName, it.total) }
}
