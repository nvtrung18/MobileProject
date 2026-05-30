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
    val budgetThreshold: Int = 80,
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
            tokenStore.budgetThreshold.collect { threshold ->
                _uiState.value = _uiState.value.copy(budgetThreshold = threshold)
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

    fun updateProfile(fullName: String, budgetThreshold: Int) {
        viewModelScope.launch {
            val result = authRepo.updateProfile(fullName, budgetThreshold)
            if (result.isSuccess) {
                // The repo already updates the tokenStore
            } else {
                // handle error if needed
            }
        }
    }

    fun changePassword(old: String, new: String) {
        viewModelScope.launch {
            authRepo.changePassword(old, new)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _uiState.value = _uiState.value.copy(loggedOut = true)
        }
    }
}

