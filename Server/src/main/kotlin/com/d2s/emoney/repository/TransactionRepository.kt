package com.d2s.emoney.repository

import com.d2s.emoney.model.Transaction
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.math.BigDecimal
import java.time.LocalDate

interface TransactionRepository : JpaRepository<Transaction, Long> {

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.user.id = :userId
        AND t.deletedAt IS NULL
        AND (cast(:categoryId as long) IS NULL OR t.category.id = :categoryId)
        AND (cast(:type as string) IS NULL OR UPPER(t.type) = UPPER(cast(:type as string)))
        AND (cast(:startDate as localdate) IS NULL OR t.transactionDate >= :startDate)
        AND (cast(:endDate as localdate) IS NULL OR t.transactionDate <= :endDate)
    """)
    fun findFiltered(
        userId: Long,
        categoryId: Long?,
        type: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        pageable: Pageable
    ): Page<Transaction>

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.user.id = :userId
        AND UPPER(t.type) = UPPER(cast(:type as string))
        AND t.deletedAt IS NULL
        AND t.transactionDate >= :startDate
        AND t.transactionDate <= :endDate
    """)
    fun sumByTypeAndPeriod(
        userId: Long, type: String,
        startDate: LocalDate, endDate: LocalDate
    ): BigDecimal

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.user.id = :userId
        AND UPPER(t.type) = UPPER(cast(:type as string))
        AND t.deletedAt IS NULL
    """)
    fun sumByType(userId: Long, type: String): BigDecimal

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.user.id = :userId
        AND UPPER(t.type) = UPPER(cast(:type as string))
        AND t.deletedAt IS NULL
        AND (cast(:categoryId as long) IS NULL OR t.category.id = :categoryId)
        AND (cast(:startDate as localdate) IS NULL OR t.transactionDate >= :startDate)
        AND (cast(:endDate as localdate) IS NULL OR t.transactionDate <= :endDate)
    """)
    fun sumByTypeAndCategoryAndPeriod(
        userId: Long, type: String, categoryId: Long?,
        startDate: LocalDate, endDate: LocalDate
    ): BigDecimal

    @Query("""
        SELECT t.category.id as categoryId, t.category.name as categoryName, SUM(t.amount) as total
        FROM Transaction t
        WHERE t.user.id = :userId
        AND t.type = 'EXPENSE'
        AND t.deletedAt IS NULL
        AND t.category IS NOT NULL
        AND t.transactionDate >= :startDate
        AND t.transactionDate <= :endDate
        GROUP BY t.category.id, t.category.name
        ORDER BY total DESC
    """)
    fun sumExpenseByCategory(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CategorySummaryProjection>
}

interface CategorySummaryProjection {
    val categoryId: Long
    val categoryName: String
    val total: BigDecimal
}
