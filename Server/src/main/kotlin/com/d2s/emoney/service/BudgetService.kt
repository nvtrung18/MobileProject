package com.d2s.emoney.service

import com.d2s.emoney.dto.budget.*
import com.d2s.emoney.exception.BadRequestException
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.model.Budget
import com.d2s.emoney.repository.BudgetRepository
import com.d2s.emoney.repository.CategoryRepository
import com.d2s.emoney.repository.TransactionRepository
import com.d2s.emoney.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@Service
@Transactional
class BudgetService(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository
) {
    fun list(userId: Long, month: Short?, year: Short?): List<BudgetResponse> =
        if (month != null && year != null)
            budgetRepository.findAllByUserIdAndMonthAndYear(userId, month, year)
                .map { BudgetResponse.from(it) }
        else
            budgetRepository.findAllByUserId(userId)
                .map { BudgetResponse.from(it) }

    fun create(userId: Long, request: BudgetRequest): BudgetResponse {
        val user = userRepository.findById(userId).orElseThrow { ResourceNotFoundException("User not found") }
        val category = request.categoryId?.let {
            categoryRepository.findById(it).orElseThrow { ResourceNotFoundException("Category not found") }
        }
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(userId, request.categoryId, request.month, request.year))
            throw BadRequestException("Budget already exists for this category and period")
        val budget = budgetRepository.save(
            Budget(user = user, name = request.name, category = category, limitAmount = request.limitAmount, month = request.month, year = request.year)
        )
        return BudgetResponse.from(budget)
    }

    fun update(userId: Long, id: Long, request: BudgetRequest): BudgetResponse {
        val budget = findOwned(userId, id)
        budget.name = request.name
        budget.limitAmount = request.limitAmount
        budget.month = request.month
        budget.year = request.year
        budget.updatedAt = OffsetDateTime.now()
        return BudgetResponse.from(budgetRepository.save(budget))
    }

    fun delete(userId: Long, id: Long) = budgetRepository.delete(findOwned(userId, id))

    fun getStatus(userId: Long, id: Long): BudgetStatusResponse {
        val budget = findOwned(userId, id)
        val start = LocalDate.of(budget.year.toInt(), budget.month.toInt(), 1)
        val end = start.withDayOfMonth(start.lengthOfMonth())
        val trackedType = budget.category?.type ?: "EXPENSE"
        val spent = transactionRepository.sumByTypeAndCategoryAndPeriod(userId, trackedType, budget.category?.id, start, end)
        val remaining = (budget.limitAmount - spent).coerceAtLeast(BigDecimal.ZERO)
        val percent = if (budget.limitAmount > BigDecimal.ZERO) spent.toDouble() / budget.limitAmount.toDouble() * 100 else 0.0
        return BudgetStatusResponse(budget.id, budget.limitAmount, spent, remaining, percent)
    }

    private fun findOwned(userId: Long, id: Long): Budget {
        val b = budgetRepository.findById(id).orElseThrow { ResourceNotFoundException("Budget not found") }
        if (b.user.id != userId) throw ResourceNotFoundException("Budget not found")
        return b
    }
}
