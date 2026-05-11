package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension để tạo DataStore singleton
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * FILE: app/src/main/java/com/example/myapplication/data/local/SettingsDataStore.kt
 *
 * Lưu trữ cài đặt người dùng bằng Jetpack DataStore (Preferences).
 * Thay thế SharedPreferences, hỗ trợ Flow/coroutines.
 */
class SettingsDataStore(private val context: Context) {

    companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_DARK_MODE_SET = booleanPreferencesKey("dark_mode_set") // phân biệt null vs false
        val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_CURRENCY = stringPreferencesKey("currency")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_JOB = stringPreferencesKey("user_job")
        val KEY_USER_PHONE = stringPreferencesKey("user_phone")
    }

    // isDarkMode: null = chưa set (dùng system), true/false = user đã chọn
    val isDarkMode: Flow<Boolean?> = context.settingsDataStore.data.map { prefs ->
        if (prefs[KEY_DARK_MODE_SET] == true) prefs[KEY_DARK_MODE] else null
    }

    val notificationsEnabled: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATIONS] ?: true
    }

    val language: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE] ?: "Tiếng Việt"
    }

    val currency: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_CURRENCY] ?: "VND (₫)"
    }

    val userName: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_USER_EMAIL] ?: ""
    }

    val userJob: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_USER_JOB] ?: ""
    }

    val userPhone: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_USER_PHONE] ?: ""
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = isDark
            prefs[KEY_DARK_MODE_SET] = true
        }
    }

    suspend fun resetDarkMode() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(KEY_DARK_MODE)
            prefs[KEY_DARK_MODE_SET] = false
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_NOTIFICATIONS] = enabled
        }
    }

    suspend fun setLanguage(lang: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = lang
        }
    }

    suspend fun setCurrency(curr: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_CURRENCY] = curr
        }
    }

    suspend fun saveUserProfile(name: String, email: String, job: String, phone: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_JOB] = job
            prefs[KEY_USER_PHONE] = phone
        }
    }

    suspend fun clearAll() {
        context.settingsDataStore.edit { it.clear() }
    }
}