package com.d2s.emoney.service

import com.d2s.emoney.dto.auth.*
import com.d2s.emoney.exception.DuplicateResourceException
import com.d2s.emoney.exception.UnauthorizedException
import com.d2s.emoney.model.User
import com.d2s.emoney.repository.UserRepository
import com.d2s.emoney.security.JwtUtil
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@Service
@Transactional
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(request.email))
            throw DuplicateResourceException("Email already in use")

        val user = userRepository.save(
            User(
                email = request.email,
                passwordHash = passwordEncoder.encode(request.password),
                fullName = request.fullName
            )
        )
        return buildAuthResponse(user)
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByEmail(request.email)
            .orElseThrow { UnauthorizedException("Invalid credentials") }
        if (!passwordEncoder.matches(request.password, user.passwordHash))
            throw UnauthorizedException("Invalid credentials")
        if (user.status != "ACTIVE")
            throw UnauthorizedException("Account is ${user.status.lowercase()}")
        return buildAuthResponse(user)
    }

    fun refresh(refreshToken: String): AuthResponse {
        if (!jwtUtil.isRefreshTokenValid(refreshToken))
            throw UnauthorizedException("Invalid or expired refresh token")
        val userId = jwtUtil.extractUserId(refreshToken)
        val user = userRepository.findById(userId)
            .orElseThrow { UnauthorizedException("User not found") }
        return buildAuthResponse(user)
    }

    fun updateProfile(userId: Long, fullName: String?, budgetThreshold: Int?): AuthResponse {
        val user = userRepository.findById(userId).orElseThrow { UnauthorizedException("Not found") }
        user.fullName = fullName
        if (budgetThreshold != null) {
            user.budgetThreshold = budgetThreshold
        }
        user.updatedAt = OffsetDateTime.now()
        return buildAuthResponse(userRepository.save(user))
    }

    fun changePassword(userId: Long, request: ChangePasswordRequest) {
        val user = userRepository.findById(userId).orElseThrow { UnauthorizedException("Not found") }
        if (!passwordEncoder.matches(request.oldPassword, user.passwordHash)) {
            throw UnauthorizedException("Incorrect old password")
        }
        user.passwordHash = passwordEncoder.encode(request.newPassword)
        user.updatedAt = OffsetDateTime.now()
        userRepository.save(user)
    }

    private fun buildAuthResponse(user: User) = AuthResponse(
        accessToken = jwtUtil.generateAccessToken(user.id, user.email, user.role),
        refreshToken = jwtUtil.generateRefreshToken(user.id, user.email, user.role),
        userId = user.id,
        email = user.email,
        fullName = user.fullName,
        role = user.role,
        budgetThreshold = user.budgetThreshold
    )
}
