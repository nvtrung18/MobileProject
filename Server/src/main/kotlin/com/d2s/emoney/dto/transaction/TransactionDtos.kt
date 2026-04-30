package com.d2s.emoney.dto.transaction

import com.d2s.emoney.model.Transaction
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

data class TransactionRequest(
    @field:NotNull @field:Positive val amount: BigDecimal,
    @field:NotBlank val type: String,           // INCOME | EXPENSE
    @field:NotNull val transactionDate: LocalDate,
    val categoryId: Long? = null,
    val note: String? = null,
    val source: String? = null                  // defaults to MANUAL
)

data class TransactionResponse(
    val id: Long,
    val categoryId: Long?,
    val categoryName: String?,
    val amount: BigDecimal,
    val type: String,
    val transactionDate: LocalDate,
    val note: String?,
    val source: String,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
) {
    companion object {
        fun from(tx: Transaction) = TransactionResponse(
            id = tx.id,
            categoryId = tx.category?.id,
            categoryName = tx.category?.name,
            amount = tx.amount,
            type = tx.type,
            transactionDate = tx.transactionDate,
            note = tx.note,
            source = tx.source,
            createdAt = tx.createdAt,
            updatedAt = tx.updatedAt
        )
    }
}

data class TransactionSummaryResponse(
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val balance: BigDecimal
)
