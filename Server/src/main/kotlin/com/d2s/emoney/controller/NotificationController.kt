package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.notification.NotificationResponse
import com.d2s.emoney.dto.notification.RegisterFcmTokenRequest
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.NotificationService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications")
class NotificationController(private val notificationService: NotificationService) {

    @GetMapping
    fun list() = ResponseEntity.ok(ApiResponse.success(notificationService.list(currentUser().id)))

    @GetMapping("/unread-count")
    fun unreadCount() =
        ResponseEntity.ok(ApiResponse.success(mapOf("count" to notificationService.unreadCount(currentUser().id))))

    @PatchMapping("/{id}/read")
    fun markRead(@PathVariable id: Long): ResponseEntity<ApiResponse<NotificationResponse>> =
        ResponseEntity.ok(ApiResponse.success(notificationService.markRead(currentUser().id, id)))

    @PatchMapping("/read-all")
    fun markAllRead(): ResponseEntity<ApiResponse<Unit>> {
        notificationService.markAllRead(currentUser().id)
        return ResponseEntity.ok(ApiResponse.success(Unit, "All notifications marked as read"))
    }

    @PostMapping("/fcm-token")
    fun registerFcmToken(@RequestBody request: RegisterFcmTokenRequest): ResponseEntity<ApiResponse<Unit>> {
        notificationService.registerFcmToken(currentUser().id, request.token)
        return ResponseEntity.ok(ApiResponse.success(Unit, "FCM token registered successfully"))
    }

    @DeleteMapping("/fcm-token")
    fun unregisterFcmToken(@RequestBody request: RegisterFcmTokenRequest): ResponseEntity<ApiResponse<Unit>> {
        notificationService.unregisterFcmToken(request.token)
        return ResponseEntity.ok(ApiResponse.success(Unit, "FCM token unregistered successfully"))
    }
}
