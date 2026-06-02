package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.FcmTokenRequest

class NotificationRepository(private val api: ApiService) {
    suspend fun list()               = safeApiCall { api.listNotifications() }
    suspend fun markRead(id: Long)   = safeApiCall { api.markNotificationRead(id) }
    suspend fun registerFcmToken(token: String) = safeApiCall { api.registerFcmToken(FcmTokenRequest(token)) }
    suspend fun unregisterFcmToken(token: String) = safeApiCall { api.unregisterFcmToken(FcmTokenRequest(token)) }
}
