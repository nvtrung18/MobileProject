package com.example.myapplication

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
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.local.SettingsDataStore
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.ui.theme.SpendingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDependencies.init(applicationContext)
        val settingsStore = AppDependencies.getSettingsStore()
        
        enableEdgeToEdge()
        setContent {
            val themeState = settingsStore.theme.collectAsState(initial = "system")
            val langState = settingsStore.language.collectAsState(initial = "vi")
            
            // Set Locale (UX part)
            val locale = java.util.Locale(langState.value)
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
}