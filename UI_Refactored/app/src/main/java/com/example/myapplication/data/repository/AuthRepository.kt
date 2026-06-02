package com.example.myapplication.data.repository

import com.example.myapplication.data.local.TokenDataStore
import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.AuthResponse
import com.example.myapplication.data.network.model.LoginRequest
import com.example.myapplication.data.network.model.RegisterRequest
import com.example.myapplication.data.AppDependencies
import kotlinx.coroutines.flow.first


class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenDataStore
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        result.onSuccess { auth ->
            tokenStore.saveSession(
                accessToken = auth.accessToken,
                refreshToken = auth.refreshToken,
                userId = auth.userId,
                fullName = auth.fullName,
                email = auth.email,
                budgetThreshold = auth.budgetThreshold
            )
            // Sync FCM token to backend
            tokenStore.fcmToken.first()?.let { fcm ->
                AppDependencies.notificationRepository.registerFcmToken(fcm)
            }
        }
        return result
    }

    suspend fun register(email: String, password: String, fullName: String?): Result<AuthResponse> {
        val result = safeApiCall { api.register(RegisterRequest(email, password, fullName)) }
        result.onSuccess { auth ->
            tokenStore.saveSession(
                accessToken = auth.accessToken,
                refreshToken = auth.refreshToken,
                userId = auth.userId,
                fullName = auth.fullName,
                email = auth.email,
                budgetThreshold = auth.budgetThreshold
            )
            // Sync FCM token to backend
            tokenStore.fcmToken.first()?.let { fcm ->
                AppDependencies.notificationRepository.registerFcmToken(fcm)
            }
        }
        return result
    }

    suspend fun updateProfile(fullName: String?, budgetThreshold: Int?): Result<AuthResponse> {
        val result = safeApiCall { api.updateProfile(com.example.myapplication.data.network.model.UpdateProfileRequest(fullName, budgetThreshold)) }
        result.onSuccess { auth ->
            tokenStore.saveSession(
                accessToken = auth.accessToken,
                refreshToken = auth.refreshToken,
                userId = auth.userId,
                fullName = auth.fullName,
                email = auth.email,
                budgetThreshold = auth.budgetThreshold
            )
        }
        return result
    }

    suspend fun changePassword(old: String, new: String): Result<Unit> {
        return safeApiCall { api.changePassword(com.example.myapplication.data.network.model.ChangePasswordRequest(old, new)) }
    }

    suspend fun logout() {
        tokenStore.fcmToken.first()?.let { fcm ->
            AppDependencies.notificationRepository.unregisterFcmToken(fcm)
        }
        tokenStore.clearSession()
    }
}
