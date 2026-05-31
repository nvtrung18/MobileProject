package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.data.local.SettingsDataStore
import com.example.myapplication.data.local.TokenDataStore
import com.example.myapplication.data.network.RetrofitClient
import com.example.myapplication.data.repository.*

/**
 * Manual DI container — single source of truth for all repositories.
 * Initialise once in MainActivity before any ViewModel is created.
 */
object AppDependencies {

    private lateinit var tokenStore: TokenDataStore
    private lateinit var settingsStore: SettingsDataStore

    val authRepository       get() = AuthRepository(RetrofitClient.apiService, tokenStore)
    val transactionRepository get() = TransactionRepository(RetrofitClient.apiService)
    val budgetRepository      get() = BudgetRepository(RetrofitClient.apiService)
    val savingsGoalRepository get() = SavingsGoalRepository(RetrofitClient.apiService)
    val statisticsRepository  get() = StatisticsRepository(RetrofitClient.apiService)
    val categoryRepository    get() = CategoryRepository(RetrofitClient.apiService)
    val notificationRepository get() = NotificationRepository(RetrofitClient.apiService)
    val aiRepository           get() = AiRepository()
    
    fun init(context: Context) {
        if (::tokenStore.isInitialized) return
        tokenStore = TokenDataStore(context.applicationContext)
        settingsStore = SettingsDataStore(context.applicationContext)
        RetrofitClient.tokenStore = tokenStore  // wire auth interceptor
    }

    fun getTokenStore() = tokenStore
    fun getSettingsStore() = settingsStore
}

