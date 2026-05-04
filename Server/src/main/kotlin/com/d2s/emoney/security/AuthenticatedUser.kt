package com.d2s.emoney.security

data class AuthenticatedUser(
    val id: Long,
    val email: String,
    val role: String
)
