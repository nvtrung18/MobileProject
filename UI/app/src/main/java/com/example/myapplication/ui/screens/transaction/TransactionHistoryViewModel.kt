package com.example.myapplication.ui.screens.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.TransactionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransactionHistoryUiState(
    val isLoading: Boolean = true,
    val transactions: List<TransactionResponse> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val error: String? = null,
    val isLastPage: Boolean = false
)

class TransactionHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppDependencies.transactionRepository

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState = _uiState.asStateFlow()

    private var currentPage = 0
    private var filterType: String? = null

    init { load() }

    fun load(type: String? = null) {
        filterType = type
        currentPage = 0
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repo.list(type = type, page = 0, size = 30)
            result.fold(
                onSuccess = { page ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        transactions = page.content,
                        totalIncome  = page.content.filter { it.type == "INCOME" }.sumOf { it.amount },
                        totalExpense = page.content.filter { it.type == "EXPENSE" }.sumOf { it.amount },
                        isLastPage   = page.last
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
                }
            )
        }
    }

    fun refresh() = load(filterType)
}
