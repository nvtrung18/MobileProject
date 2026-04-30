package com.d2s.emoney.dto.goal

import com.d2s.emoney.model.SavingsGoal
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

data class SavingsGoalRequest(
    @field:NotBlank val name: String,
    @field:NotNull @field:Positive val targetAmount: BigDecimal,
    @field:NotNull val deadline: LocalDate
)

data class ContributeRequest(
    @field:NotNull @field:Positive val amount: BigDecimal
)

data class SavingsGoalResponse(
    val id: Long,
    val name: String,
    val targetAmount: BigDecimal,
    val savedAmount: BigDecimal,
    val deadline: LocalDate,
    val isCompleted: Boolean,
    val progressPercent: Double,
    val createdAt: OffsetDateTime
) {
    companion object {
        fun from(g: SavingsGoal) = SavingsGoalResponse(
            id = g.id,
            name = g.name,
            targetAmount = g.targetAmount,
            savedAmount = g.savedAmount,
            deadline = g.deadline,
            isCompleted = g.isCompleted,
            progressPercent = if (g.targetAmount > BigDecimal.ZERO)
                g.savedAmount.toDouble() / g.targetAmount.toDouble() * 100 else 0.0,
            createdAt = g.createdAt
        )
    }
}
