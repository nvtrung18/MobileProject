package com.example.ui_emoney

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.ui_emoney.data.AppDependencies
import com.example.ui_emoney.data.local.SettingsDataStore
import com.example.ui_emoney.navigation.AppNavigation
import com.example.ui_emoney.ui.theme.SpendingAppTheme

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.ui_emoney.worker.DailyReminderWorker
import java.util.concurrent.TimeUnit
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDependencies.init(applicationContext)
        val settingsStore = AppDependencies.getSettingsStore()
        
        com.example.ui_emoney.utils.CurrencyManager.fetchExchangeRates()
        setupNotifications()
        syncFcmToken()

        enableEdgeToEdge()
        setContent {
            val themeState = settingsStore.theme.collectAsState(initial = "system")
            val langState = settingsStore.language.collectAsState(initial = "vi")
            
            // Set Locale (UX part)
            val locale = java.util.Locale.forLanguageTag(langState.value)
            java.util.Locale.setDefault(locale)
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)

            val isDark = when (themeState.value) {
                "dark" -> true
                "light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            SpendingAppTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavigation(navController = navController)
                }
            }
        }
    }

    private fun setupNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val workRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DailyReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun syncFcmToken() {
        val scope = CoroutineScope(Dispatchers.IO)
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (!task.isSuccessful) return@addOnCompleteListener
                val token = task.result ?: return@addOnCompleteListener
                scope.launch {
                    val tokenStore = AppDependencies.getTokenStore()
                    tokenStore.saveFcmToken(token)
                    val accessToken = tokenStore.accessToken.first()
                    if (!accessToken.isNullOrEmpty()) {
                        AppDependencies.notificationRepository.registerFcmToken(token)
                    }
                }
            }
        } catch (e: Exception) {
            // Firebase might not be configured yet (missing google-services.json)
            // Guarding here ensures the app runs perfectly even without google-services.json
            e.printStackTrace()
        }
    }
}