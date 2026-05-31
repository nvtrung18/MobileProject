package com.example.myapplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull

val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_tokens")

class TokenDataStore(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN  = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID       = longPreferencesKey("user_id")
        private val KEY_FULL_NAME     = stringPreferencesKey("full_name")
        private val KEY_EMAIL         = stringPreferencesKey("email")
        private val KEY_BUDGET_THRESHOLD = androidx.datastore.preferences.core.intPreferencesKey("budget_threshold")
        private val KEY_FCM_TOKEN     = stringPreferencesKey("fcm_token")
    }

    val accessToken: Flow<String?> = context.tokenDataStore.data.map { it[KEY_ACCESS_TOKEN] }
    val refreshToken: Flow<String?> = context.tokenDataStore.data.map { it[KEY_REFRESH_TOKEN] }
    val userId:      Flow<Long?>   = context.tokenDataStore.data.map { it[KEY_USER_ID] }
    val fullName:    Flow<String?> = context.tokenDataStore.data.map { it[KEY_FULL_NAME] }
    val email:       Flow<String?> = context.tokenDataStore.data.map { it[KEY_EMAIL] }
    val budgetThreshold: Flow<Int> = context.tokenDataStore.data.map { it[KEY_BUDGET_THRESHOLD] ?: 80 }
    val fcmToken: Flow<String?> = context.tokenDataStore.data.map { it[KEY_FCM_TOKEN] }

    suspend fun saveFcmToken(token: String) {
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_FCM_TOKEN] = token
        }
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String?,
        userId: Long,
        fullName: String?,
        email: String,
        budgetThreshold: Int? = null
    ) {
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN]  = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken ?: ""
            prefs[KEY_USER_ID]       = userId
            prefs[KEY_FULL_NAME]     = fullName ?: ""
            prefs[KEY_EMAIL]         = email
            if (budgetThreshold != null) {
                prefs[KEY_BUDGET_THRESHOLD] = budgetThreshold
            }
        }
    }

    suspend fun clearSession() {
        val currentToken = context.tokenDataStore.data.map { it[KEY_FCM_TOKEN] }.firstOrNull()
        context.tokenDataStore.edit { prefs ->
            prefs.clear()
            if (currentToken != null) {
                prefs[KEY_FCM_TOKEN] = currentToken
            }
        }
    }
}
