package com.example.myapplication.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val fullName: String = "",
    val email: String = "",
    val loggedOut: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepo  = AppDependencies.authRepository
    private val tokenStore = AppDependencies.getTokenStore()

    private val _uiState = MutableStateFlow(SettingsUiState())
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
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _uiState.value = _uiState.value.copy(loggedOut = true)
        }
    }
}
