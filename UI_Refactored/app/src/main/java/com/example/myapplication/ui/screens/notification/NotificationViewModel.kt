package com.example.myapplication.ui.screens.notification

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.NotificationResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotificationUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationResponse> = emptyList(),
    val error: String? = null
)

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppDependencies.notificationRepository

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repo.list().fold(
                onSuccess = { _uiState.value = _uiState.value.copy(isLoading = false, notifications = it) },
                onFailure = { _uiState.value = _uiState.value.copy(isLoading = false, error = it.message) }
            )
        }
    }

    fun markRead(id: Long) {
        viewModelScope.launch {
            repo.markRead(id).onSuccess {
                _uiState.value = _uiState.value.copy(
                    notifications = _uiState.value.notifications.map {
                        if (it.id == id) it.copy(readStatus = true) else it
                    }
                )
            }
        }
    }
}
