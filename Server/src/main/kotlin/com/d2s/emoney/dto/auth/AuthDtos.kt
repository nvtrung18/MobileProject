package com.d2s.emoney.dto.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank @field:Email val email: String,
    @field:NotBlank @field:Size(min = 6, message = "Password must be at least 6 characters")
    val password: String,
    val fullName: String? = null
)

data class LoginRequest(
    @field:NotBlank @field:Email val email: String,
    @field:NotBlank val password: String
)

data class RefreshRequest(
    @field:NotBlank val refreshToken: String
)

data class UpdateProfileRequest(
    val fullName: String?,
    val budgetThreshold: Int?
)

data class ChangePasswordRequest(
    @field:NotBlank val oldPassword: String,
    @field:NotBlank @field:Size(min = 6, message = "Password must be at least 6 characters") val newPassword: String
)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: Long,
    val email: String,
    val fullName: String?,
    val role: String,
    val budgetThreshold: Int
)
