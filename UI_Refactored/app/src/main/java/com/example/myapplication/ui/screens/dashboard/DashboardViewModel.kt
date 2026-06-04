package com.example.myapplication.ui.screens.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.DashboardResponse
import com.example.myapplication.data.network.model.TransactionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val fullName: String = "",
    val email: String = "",
    val dashboard: DashboardResponse? = null,
    val recentTransactions: List<TransactionResponse> = emptyList(),
    val unreadNotificationsCount: Int = 0,
    val error: String? = null
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepo  = AppDependencies.statisticsRepository
    private val txRepo     = AppDependencies.transactionRepository
    private val notifRepo  = AppDependencies.notificationRepository
    private val tokenStore = AppDependencies.getTokenStore()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            tokenStore.fullName.collect { name ->
                _uiState.value = _uiState.value.copy(fullName = name ?: "")
            }
        }
        viewModelScope.launch {
            tokenStore.email.collect { email ->
                _uiState.value = _uiState.value.copy(email = email ?: "")
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val dashResult  = statsRepo.getDashboard()
            val txResult    = txRepo.list(page = 0, size = 5)
            val notifResult = notifRepo.list()

            val unreadCount = notifResult.getOrNull()?.count { !it.readStatus } ?: 0

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                dashboard = dashResult.getOrNull(),
                recentTransactions = txResult.getOrNull()?.content ?: emptyList(),
                unreadNotificationsCount = unreadCount,
                error = dashResult.exceptionOrNull()?.message
                    ?: txResult.exceptionOrNull()?.message
                    ?: notifResult.exceptionOrNull()?.message
            )
        }
    }
}
