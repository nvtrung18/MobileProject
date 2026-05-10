package com.example.myapplication.data.network

import com.example.myapplication.data.local.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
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
    const val BASE_URL = "http://10.0.2.2:8080/"

    // Populated once after login by calling RetrofitClient.tokenStore = ...
    var tokenStore: TokenDataStore? = null

    /** Injects Authorization header on every request (skips auth endpoints) */
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val url = original.url.toString()

        // Skip auth endpoints — they don't need a token
        if (url.contains("/api/auth/")) {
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

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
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
