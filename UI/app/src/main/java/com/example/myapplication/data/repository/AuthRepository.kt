package com.example.myapplication.data.repository

import com.example.myapplication.data.local.TokenDataStore
import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.LoginRequest

sealed class AuthResult {
    data class Success(val email: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenDataStore
) {
    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val response = api.login(LoginRequest(email, password))

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.data != null) {
                    tokenStore.saveTokens(
                        accessToken  = body.data.accessToken,
                        refreshToken = body.data.refreshToken
                    )
                    AuthResult.Success(email)
                } else {
                    AuthResult.Error(body?.message ?: "Đăng nhập thất bại")
                }
            } else {
                // Parse error body for the server's message field
                val errorMsg = when (response.code()) {
                    401 -> "Email hoặc mật khẩu không đúng"
                    403 -> "Tài khoản bị khoá"
                    else -> "Lỗi máy chủ (${response.code()})"
                }
                AuthResult.Error(errorMsg)
            }
        } catch (e: java.net.ConnectException) {
            AuthResult.Error("Không thể kết nối tới máy chủ. Kiểm tra kết nối mạng.")
        } catch (e: java.net.SocketTimeoutException) {
            AuthResult.Error("Máy chủ phản hồi quá chậm. Vui lòng thử lại.")
        } catch (e: Exception) {
            AuthResult.Error("Lỗi không xác định: ${e.localizedMessage}")
        }
    }
}
