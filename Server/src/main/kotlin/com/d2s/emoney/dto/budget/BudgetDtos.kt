package com.d2s.emoney.dto.budget

import com.d2s.emoney.model.Budget
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.OffsetDateTime

data class BudgetRequest(
    @field:NotNull @field:Positive val limitAmount: BigDecimal,
    val name: String? = null,
    @field:NotNull @field:Min(1) @field:Max(12) val month: Short,
    @field:NotNull val year: Short,
    val categoryId: Long? = null
)

data class BudgetResponse(
    val id: Long,
    val name: String?,
    val categoryId: Long?,
    val categoryName: String?,
    val limitAmount: BigDecimal,
    val month: Short,
    val year: Short,
    val createdAt: OffsetDateTime
) {
    companion object {
        fun from(b: Budget) = BudgetResponse(
            id = b.id,
            name = b.name,
            categoryId = b.category?.id,
            categoryName = b.category?.name,
            limitAmount = b.limitAmount,
            month = b.month,
            year = b.year,
            createdAt = b.createdAt
        )
    }
}

data class BudgetStatusResponse(
    val budgetId: Long,
    val limitAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val percentUsed: Double
)
