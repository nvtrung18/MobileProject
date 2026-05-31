package com.d2s.emoney.dto.notification

import com.d2s.emoney.model.Notification
import java.time.OffsetDateTime

data class NotificationResponse(
    val id: Long,
    val title: String,
    val message: String,
    val type: String?,
    val readStatus: Boolean,
    val createdAt: OffsetDateTime
) {
    companion object {
        fun from(n: Notification) = NotificationResponse(
            id = n.id,
            title = n.title,
            message = n.message,
            type = n.type,
            readStatus = n.readStatus,
            createdAt = n.createdAt
        )
    }
}

data class RegisterFcmTokenRequest(
    val token: String
)

