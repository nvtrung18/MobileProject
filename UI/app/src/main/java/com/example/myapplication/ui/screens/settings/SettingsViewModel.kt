package com.example.myapplication.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/settings/SettingsViewModel.kt
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SettingsDataStore(application)

    // ── Đọc từ DataStore ──────────────────────────────────────────────────────

    val isDarkMode: StateFlow<Boolean?> = store.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val notificationsEnabled: StateFlow<Boolean> = store.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val language: StateFlow<String> = store.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Tiếng Việt")

    val currency: StateFlow<String> = store.currency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "VND (₫)")

    val userName: StateFlow<String> = store.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userEmail: StateFlow<String> = store.userEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userJob: StateFlow<String> = store.userJob
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userPhone: StateFlow<String> = store.userPhone
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    // ── Ghi vào DataStore ─────────────────────────────────────────────────────

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch { store.setDarkMode(isDark) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { store.setNotificationsEnabled(enabled) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { store.setLanguage(lang) }
    }

    fun setCurrency(curr: String) {
        viewModelScope.launch { store.setCurrency(curr) }
    }

    fun saveProfile(name: String, email: String, job: String, phone: String) {
        viewModelScope.launch { store.saveUserProfile(name, email, job, phone) }
    }

    fun logout() {
        viewModelScope.launch { store.clearAll() }
    }
}