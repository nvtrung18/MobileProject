package com.example.myapplication.data.network

import com.example.myapplication.data.local.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * Base URL of the Spring Boot server.
     * - Android Emulator  → 10.0.2.2 maps to host machine localhost
     * - Physical device   → replace with your machine's LAN IP, e.g. 192.168.x.x
     */
    const val BASE_URL = "http://10.216.168.219:8080/"

    // Populated once after login by calling RetrofitClient.tokenStore = ...
    var tokenStore: TokenDataStore? = null

    /** Injects Authorization header on every request (skips auth endpoints) */
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()

        // Skip auth endpoints that don't need a token
        val url = original.url.toString()
        if (url.contains("/api/auth/login") || url.contains("/api/auth/register") || url.contains("/api/auth/refresh")) {
            return@Interceptor chain.proceed(original)
        }

        val token = tokenStore?.let { store ->
            runBlocking { store.accessToken.first() }
        }

        val request = if (token != null) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else original

        chain.proceed(request)
    }

    /**
     * Automatically refreshes the JWT when a 401 is received.
     *
     * Flow:
     * 1. OkHttp receives 401
     * 2. This Authenticator fires, reads the refresh token from DataStore
     * 3. Calls POST /api/auth/refresh synchronously (on the OkHttp thread)
     * 4. On success: saves new tokens, retries the original request with the new access token
     * 5. On failure / no refresh token: returns null → caller gets 401
     */
    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            val url = response.request.url.toString()
            // Don't attempt refresh on auth endpoints themselves
            if (url.contains("/api/auth/login") ||
                url.contains("/api/auth/register") ||
                url.contains("/api/auth/refresh")) return null

            // Don't retry more than once
            if (response.responseCount() >= 2) return null

            val store = tokenStore ?: return null
            // ✅ Fix: read refreshToken (not accessToken) for the refresh call
            val refreshToken = runBlocking { store.refreshToken.first() } ?: return null

            // Build a bare OkHttp client (no interceptors) to avoid recursion
            val refreshClient = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val refreshRetrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(refreshClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)

            return try {
                val refreshCall = refreshRetrofit.refreshToken(
                    com.example.myapplication.data.network.model.RefreshTokenRequest(refreshToken)
                )
                val refreshResponse = refreshCall.execute()

                if (refreshResponse.isSuccessful) {
                    val apiResponse = refreshResponse.body()
                    if (apiResponse?.success == true && apiResponse.data != null) {
                        val auth = apiResponse.data
                        // Persist the new tokens
                        runBlocking {
                            store.saveSession(
                                accessToken = auth.accessToken,
                                refreshToken = auth.refreshToken ?: refreshToken,
                                userId = auth.userId,
                                fullName = auth.fullName ?: runBlocking { store.fullName.first() },
                                email = auth.email,
                                budgetThreshold = auth.budgetThreshold
                            )
                        }
                        // Retry original request with new access token
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${auth.accessToken}")
                            .build()
                    } else {
                        // Refresh failed → force logout by clearing session
                        runBlocking { store.clearSession() }
                        null
                    }
                } else {
                    // Refresh failed → force logout by clearing session
                    runBlocking { store.clearSession() }
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)   // fires on 401 responses
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

/** Helper: count how many times a response has been redirected/retried */
private fun Response.responseCount(): Int {
    var count = 1
    var prior = priorResponse
    while (prior != null) {
        count++
        prior = prior.priorResponse
    }
    return count
}
