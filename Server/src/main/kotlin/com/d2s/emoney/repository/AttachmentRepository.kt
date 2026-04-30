package com.d2s.emoney.repository

import com.d2s.emoney.model.Attachment
import org.springframework.data.jpa.repository.JpaRepository

interface AttachmentRepository : JpaRepository<Attachment, Long> {
    fun findAllByTransactionId(transactionId: Long): List<Attachment>
}
