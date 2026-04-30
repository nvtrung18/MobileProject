package com.d2s.emoney.service

import com.d2s.emoney.dto.notification.NotificationResponse
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.repository.NotificationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class NotificationService(private val notificationRepository: NotificationRepository) {

    fun list(userId: Long): List<NotificationResponse> =
        notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
            .map { NotificationResponse.from(it) }

    fun unreadCount(userId: Long): Long =
        notificationRepository.countByUserIdAndReadStatusFalse(userId)

    fun markRead(userId: Long, id: Long): NotificationResponse {
        val notif = notificationRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Notification not found") }
        if (notif.user.id != userId) throw ResourceNotFoundException("Notification not found")
        notif.readStatus = true
        return NotificationResponse.from(notificationRepository.save(notif))
    }

    fun markAllRead(userId: Long) {
        notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
            .filter { !it.readStatus }
            .forEach { it.readStatus = true; notificationRepository.save(it) }
    }
}
