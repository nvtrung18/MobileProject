package com.d2s.emoney.service

import com.d2s.emoney.dto.notification.NotificationResponse
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.model.User
import com.d2s.emoney.model.Notification
import com.d2s.emoney.model.UserFcmToken
import com.d2s.emoney.repository.NotificationRepository
import com.d2s.emoney.repository.UserFcmTokenRepository
import com.d2s.emoney.repository.UserRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification as FcmNotification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@Service
@Transactional
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val userFcmTokenRepository: UserFcmTokenRepository,
    private val userRepository: UserRepository
) {
    private val log = LoggerFactory.getLogger(NotificationService::class.java)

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

    fun registerFcmToken(userId: Long, token: String) {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found") }

        val existing = userFcmTokenRepository.findByFcmToken(token)
        if (existing != null) {
            if (existing.user.id == userId) {
                // Already registered to this user, nothing to do
                return
            } else {
                // Registered to another user, update ownership
                existing.user = user
                userFcmTokenRepository.save(existing)
                log.info("Reassigned FCM token to user ID: $userId")
                return
            }
        }

        userFcmTokenRepository.save(UserFcmToken(user = user, fcmToken = token))
        log.info("Registered new FCM token for user ID: $userId")
    }

    fun unregisterFcmToken(token: String) {
        val existing = userFcmTokenRepository.findByFcmToken(token)
        if (existing != null) {
            userFcmTokenRepository.delete(existing)
            log.info("Unregistered FCM token")
        }
    }

    fun createAndSendNotification(user: User, title: String, message: String, type: String): Notification {
        val notif = notificationRepository.save(
            Notification(
                user = user,
                title = title,
                message = message,
                type = type,
                readStatus = false
            )
        )
        sendPushNotification(user.id, title, message)
        return notif
    }

    fun sendPushNotification(userId: Long, title: String, message: String) {
        if (FirebaseApp.getApps().isEmpty()) {
            log.warn("Cannot send push notification to user ID: $userId. Firebase Admin SDK not initialized.")
            return
        }

        val tokens = userFcmTokenRepository.findAllByUserId(userId)
        if (tokens.isEmpty()) {
            log.info("No registered FCM tokens found for user ID: $userId. Push notification skipped.")
            return
        }

        val messaging = FirebaseMessaging.getInstance()
        for (userToken in tokens) {
            try {
                val fcmNotification = FcmNotification.builder()
                    .setTitle(title)
                    .setBody(message)
                    .build()

                val payload = Message.builder()
                    .setNotification(fcmNotification)
                    .setToken(userToken.fcmToken)
                    .build()

                messaging.sendAsync(payload)
                log.info("Sent push notification to device token: ${userToken.fcmToken}")
            } catch (e: Exception) {
                log.error("Failed to send push notification to token: ${userToken.fcmToken}", e)
                // Clean up invalid tokens if we receive token-specific errors
                if (e.message?.contains("registration-token-not-registered") == true ||
                    e.message?.contains("invalid-registration-token") == true) {
                    userFcmTokenRepository.delete(userToken)
                    log.info("Cleaned up invalid token: ${userToken.fcmToken}")
                }
            }
        }
    }
}
