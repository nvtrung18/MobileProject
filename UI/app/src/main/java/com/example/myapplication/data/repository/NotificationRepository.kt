package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService

class NotificationRepository(private val api: ApiService) {
    suspend fun list()               = safeApiCall { api.listNotifications() }
    suspend fun markRead(id: Long)   = safeApiCall { api.markNotificationRead(id) }
}
