package com.d2s.emoney.repository

import com.d2s.emoney.model.Notification
import org.springframework.data.jpa.repository.JpaRepository

interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findAllByUserIdOrderByCreatedAtDesc(userId: Long): List<Notification>
    fun countByUserIdAndReadStatusFalse(userId: Long): Long
    fun existsByUserIdAndTypeAndTitle(userId: Long, type: String, title: String): Boolean
}
