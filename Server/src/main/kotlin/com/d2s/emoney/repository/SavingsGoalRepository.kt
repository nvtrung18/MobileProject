package com.d2s.emoney.repository

import com.d2s.emoney.model.SavingsGoal
import org.springframework.data.jpa.repository.JpaRepository

interface SavingsGoalRepository : JpaRepository<SavingsGoal, Long> {
    fun findAllByUserId(userId: Long): List<SavingsGoal>
    fun countByUserIdAndIsCompletedFalse(userId: Long): Long
    fun findAllByIsCompletedFalse(): List<SavingsGoal>
}
