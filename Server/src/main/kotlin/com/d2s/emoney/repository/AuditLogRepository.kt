package com.d2s.emoney.repository

import com.d2s.emoney.model.AuditLog
import org.springframework.data.jpa.repository.JpaRepository

interface AuditLogRepository : JpaRepository<AuditLog, Long> {
    fun findTop50ByUserIdOrderByTimestampDesc(userId: Long): List<AuditLog>
}
