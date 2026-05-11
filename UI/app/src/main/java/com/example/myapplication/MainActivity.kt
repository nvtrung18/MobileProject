package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.ui.components.LocalCurrency
import com.example.myapplication.ui.theme.SpendingAppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDependencies.init(applicationContext)   // initialise DI + auth interceptor
        enableEdgeToEdge()

        val settingsStore = SettingsDataStore(applicationContext)

        setContent {
            // Theo dõi dark mode preference từ DataStore dưới dạng State
            val isDarkModePref by settingsStore.isDarkMode.collectAsState(initial = null)
            val systemDark = isSystemInDarkTheme()
            // null = chưa set → dùng system; true/false = user đã chọn
            val useDarkTheme = isDarkModePref ?: systemDark

            val currencyPref by settingsStore.currency.collectAsState(initial = "VND (₫)")
            val languagePref by settingsStore.language.collectAsState(initial = "vi")
            
            LaunchedEffect(languagePref) {
                com.example.myapplication.ui.components.currentAppLanguage = languagePref
            }

            SpendingAppTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    CompositionLocalProvider(LocalCurrency provides currencyPref) {
                        AppNavigation(navController = navController)
                    }
                }
            }
        }
    }
}