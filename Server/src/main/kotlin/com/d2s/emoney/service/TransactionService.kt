package com.d2s.emoney.service

import com.d2s.emoney.dto.transaction.*
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.model.AuditLog
import com.d2s.emoney.model.Transaction
import com.d2s.emoney.repository.*
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.OffsetDateTime

@Service
@Transactional
class TransactionService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val auditLogRepository: AuditLogRepository,
    private val objectMapper: ObjectMapper
) {
    fun create(userId: Long, request: TransactionRequest): TransactionResponse {
        val user = userRepository.findById(userId).orElseThrow { ResourceNotFoundException("User not found") }
        val category = request.categoryId?.let {
            categoryRepository.findById(it).orElseThrow { ResourceNotFoundException("Category not found") }
        }
        val tx = transactionRepository.save(
            Transaction(
                user = user, category = category,
                amount = request.amount, type = request.type,
                transactionDate = request.transactionDate,
                note = request.note, source = request.source ?: "MANUAL"
            )
        )
        audit(user.id, "CREATE_TRANSACTION", "Transaction", tx.id, newValue = objectMapper.writeValueAsString(TransactionResponse.from(tx)))
        return TransactionResponse.from(tx)
    }

    fun list(
        userId: Long, categoryId: Long?, type: String?,
        startDate: LocalDate?, endDate: LocalDate?, pageable: Pageable
    ): Page<TransactionResponse> =
        transactionRepository.findFiltered(userId, categoryId, type, startDate, endDate, pageable)
            .map { TransactionResponse.from(it) }

    fun getById(userId: Long, id: Long): TransactionResponse =
        TransactionResponse.from(findOwned(userId, id))

    fun update(userId: Long, id: Long, request: TransactionRequest): TransactionResponse {
        val tx = findOwned(userId, id)
        val oldValue = objectMapper.writeValueAsString(TransactionResponse.from(tx))
        val category = request.categoryId?.let {
            categoryRepository.findById(it).orElseThrow { ResourceNotFoundException("Category not found") }
        }
        tx.apply {
            amount = request.amount; type = request.type
            transactionDate = request.transactionDate; note = request.note
            this.category = category; source = request.source ?: source
            updatedAt = OffsetDateTime.now()
        }
        val saved = transactionRepository.save(tx)
        audit(userId, "UPDATE_TRANSACTION", "Transaction", id, oldValue, objectMapper.writeValueAsString(TransactionResponse.from(saved)))
        return TransactionResponse.from(saved)
    }

    fun delete(userId: Long, id: Long) {
        val tx = findOwned(userId, id)
        tx.deletedAt = OffsetDateTime.now()
        tx.updatedAt = OffsetDateTime.now()
        transactionRepository.save(tx)
        audit(userId, "DELETE_TRANSACTION", "Transaction", id)
    }

    fun getSummary(userId: Long, startDate: LocalDate, endDate: LocalDate): TransactionSummaryResponse {
        val income = transactionRepository.sumByTypeAndPeriod(userId, "INCOME", startDate, endDate)
        val expense = transactionRepository.sumByTypeAndPeriod(userId, "EXPENSE", startDate, endDate)
        return TransactionSummaryResponse(income, expense, income - expense)
    }

    private fun findOwned(userId: Long, id: Long): Transaction {
        val tx = transactionRepository.findById(id).orElseThrow { ResourceNotFoundException("Transaction not found") }
        if (tx.user.id != userId || tx.deletedAt != null) throw ResourceNotFoundException("Transaction not found")
        return tx
    }

    private fun audit(userId: Long, action: String, entity: String, entityId: Long, oldValue: String? = null, newValue: String? = null) {
        val user = userRepository.findById(userId).orElse(null) ?: return
        auditLogRepository.save(AuditLog(user = user, action = action, entityType = entity, entityId = entityId, oldValue = oldValue, newValue = newValue))
    }
}
