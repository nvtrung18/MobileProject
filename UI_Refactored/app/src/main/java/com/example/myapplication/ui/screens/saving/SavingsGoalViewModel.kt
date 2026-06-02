package com.example.myapplication.ui.screens.saving

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.SavingsGoalRequest
import com.example.myapplication.data.network.model.SavingsGoalResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavingsGoalUiState(
    val isLoading: Boolean = true,
    val goals: List<SavingsGoalResponse> = emptyList(),
    val error: String? = null
)

class SavingsGoalViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppDependencies.savingsGoalRepository

    private val _uiState = MutableStateFlow(SavingsGoalUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.goals.isEmpty(), error = null)
            repo.list().fold(
                onSuccess = { _uiState.value = _uiState.value.copy(isLoading = false, goals = it) },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    fun create(name: String, targetAmount: Double, deadline: String) {
        viewModelScope.launch {
            repo.create(SavingsGoalRequest(name, targetAmount, deadline)).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }

    fun contribute(id: Long, amount: Long) {
        viewModelScope.launch {
            repo.contribute(id, amount).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }
}
