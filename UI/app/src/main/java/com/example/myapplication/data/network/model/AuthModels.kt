package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

// ── Request ────────────────────────────────────────────────────────────────────

data class LoginRequest(
    val email: String,
    val password: String
)

// ── Server wrapper (ApiResponse<T>) ────────────────────────────────────────────

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String
)

// ── Auth response payload ──────────────────────────────────────────────────────

data class AuthResponse(
    @SerializedName("accessToken")  val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("tokenType")    val tokenType: String = "Bearer"
)
