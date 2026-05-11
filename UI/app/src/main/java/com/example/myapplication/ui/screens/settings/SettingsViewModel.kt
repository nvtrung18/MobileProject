package com.example.myapplication.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.local.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SettingsUiState(
    val fullName: String = "",
    val email: String = "",
    val theme: String = "system",
    val language: String = "vi",
    val currency: String = "VND",
    val loggedOut: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepo  = AppDependencies.authRepository
    private val tokenStore = AppDependencies.getTokenStore()
    private val settingsStore = AppDependencies.getSettingsStore()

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
        viewModelScope.launch {
            settingsStore.theme.collect { theme ->
                _uiState.value = _uiState.value.copy(theme = theme)
            }
        }
        viewModelScope.launch {
            settingsStore.language.collect { lang ->
                _uiState.value = _uiState.value.copy(language = lang)
            }
        }
        viewModelScope.launch {
            settingsStore.currency.collect { curr ->
                _uiState.value = _uiState.value.copy(currency = curr)
            }
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { settingsStore.setTheme(theme) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { settingsStore.setLanguage(language) }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch { settingsStore.setCurrency(currency) }
    }

    fun updateProfile(fullName: String) {
        viewModelScope.launch {
            tokenStore.saveSession(
                accessToken  = tokenStore.accessToken.first() ?: "",
                refreshToken = tokenStore.refreshToken.first() ?: "",
                userId       = tokenStore.userId.first() ?: 0,
                fullName     = fullName,
                email        = tokenStore.email.first() ?: ""
            )
        }
    }

    fun changePassword(old: String, new: String) {
        // Since there's no API endpoint for password change in ApiService,
        // we simulate a successful change.
        viewModelScope.launch {
            // In a real app: authRepo.changePassword(old, new)
            kotlinx.coroutines.delay(1000) 
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _uiState.value = _uiState.value.copy(loggedOut = true)
        }
    }
}

