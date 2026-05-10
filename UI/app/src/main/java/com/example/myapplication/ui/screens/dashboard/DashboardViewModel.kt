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
    val dashboard: DashboardResponse? = null,
    val recentTransactions: List<TransactionResponse> = emptyList(),
    val error: String? = null
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepo  = AppDependencies.statisticsRepository
    private val txRepo     = AppDependencies.transactionRepository
    private val tokenStore = AppDependencies.getTokenStore()

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Collect user name from DataStore
            tokenStore.fullName.collect { name ->
                _uiState.value = _uiState.value.copy(fullName = name ?: "")
            }
        }
        viewModelScope.launch {
            val dashResult = statsRepo.getDashboard()
            val txResult   = txRepo.list(page = 0, size = 5)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                dashboard = dashResult.getOrNull(),
                recentTransactions = txResult.getOrNull()?.content ?: emptyList(),
                error = dashResult.exceptionOrNull()?.message
                    ?: txResult.exceptionOrNull()?.message
            )
        }
    }
}
