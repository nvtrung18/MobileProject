package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.auth.*
import com.d2s.emoney.service.AuthService
import com.d2s.emoney.security.currentUser
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
class AuthController(private val authService: AuthService) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<ApiResponse<AuthResponse>> =
        ResponseEntity.status(201).body(ApiResponse.success(authService.register(request), "Registered successfully"))

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> =
        ResponseEntity.ok(ApiResponse.success(authService.login(request), "Login successful"))

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshRequest): ResponseEntity<ApiResponse<AuthResponse>> =
        ResponseEntity.ok(ApiResponse.success(authService.refresh(request.refreshToken), "Token refreshed"))

    @PutMapping("/profile")
    fun updateProfile(
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<ApiResponse<AuthResponse>> =
        ResponseEntity.ok(ApiResponse.success(authService.updateProfile(currentUser().id, request.fullName, request.budgetThreshold), "Profile updated"))

    @PutMapping("/password")
    fun changePassword(
        @Valid @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<ApiResponse<Unit>> {
        authService.changePassword(currentUser().id, request)
        return ResponseEntity.ok(ApiResponse.success(Unit, "Password changed successfully"))
    }
}
