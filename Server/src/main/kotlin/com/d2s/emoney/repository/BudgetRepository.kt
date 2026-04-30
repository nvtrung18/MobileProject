package com.d2s.emoney.repository

import com.d2s.emoney.model.Budget
import org.springframework.data.jpa.repository.JpaRepository

interface BudgetRepository : JpaRepository<Budget, Long> {
    fun findAllByUserId(userId: Long): List<Budget>
    fun findAllByUserIdAndMonthAndYear(userId: Long, month: Short, year: Short): List<Budget>
    fun existsByUserIdAndCategoryIdAndMonthAndYear(
        userId: Long, categoryId: Long?, month: Short, year: Short
    ): Boolean
}
