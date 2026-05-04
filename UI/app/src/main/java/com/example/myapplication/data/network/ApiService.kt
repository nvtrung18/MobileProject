package com.example.myapplication.data.network

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.AuthResponse
import com.example.myapplication.data.network.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthResponse>>
}
