package com.example.myapplication.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.components.AppBottomNavBar
import com.example.myapplication.ui.screens.auth.LoginScreen
import com.example.myapplication.ui.screens.auth.RegisterScreen
import com.example.myapplication.ui.screens.budget.BudgetScreen
import com.example.myapplication.ui.screens.chatbot.ChatbotScreen
import com.example.myapplication.ui.screens.dashboard.DashboardScreen
import com.example.myapplication.ui.screens.notification.NotificationScreen
import com.example.myapplication.ui.screens.report.ReportScreen
import com.example.myapplication.ui.screens.saving.SavingGoalScreen
import com.example.myapplication.ui.screens.scanner.ScannerScreen
import com.example.myapplication.ui.screens.settings.SettingsScreen
import com.example.myapplication.ui.screens.transaction.AddEditTransactionScreen
import com.example.myapplication.ui.screens.transaction.TransactionHistoryScreen

/**
 * FILE: app/src/main/java/com/example/myapplication/navigation/AppNavigation.kt
 */

private val bottomNavRoutes = setOf("dashboard", "report", "saving", "settings")

@Composable
fun AppNavigation(navController: NavHostController) {
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavBar(
                    currentRoute = currentRoute ?: "dashboard",
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("dashboard") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddTransaction = { navController.navigate("transaction/add") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(if (showBottomBar) innerPadding else PaddingValues())) {
            NavHost(navController = navController, startDestination = "login") {

                // ── Auth ──────────────────────────────────────────────────────
                composable("login") {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate("dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onNavigateToRegister = { navController.navigate("register") }
                    )
                }

                composable("register") {
                    RegisterScreen(
                        onRegisterSuccess = {
                            navController.navigate("dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }

                // ── Main tabs ─────────────────────────────────────────────────
                composable("dashboard") {
                    DashboardScreen(
                        onNavigateToTransactions = { navController.navigate("transaction/history") },
                        onNavigateToBudget = { navController.navigate("budget") },
                        onNavigateToScanner = { navController.navigate("scanner") },
                        onNavigateToChatbot = { navController.navigate("chatbot") },
                        onNavigateToNotifications = { navController.navigate("notifications") },
                        onTransactionClick = { id -> navController.navigate("transaction/edit/$id") }
                    )
                }

                composable("report") {
                    ReportScreen(onBack = { navController.popBackStack() })
                }

                composable("saving") {
                    SavingGoalScreen(onBack = { navController.popBackStack() })
                }

                // Settings nhận onThemeChanged – không cần callback vì
                // MainActivity đã observe DataStore trực tiếp → recompose tự động
                composable("settings") {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                        // onThemeChanged không cần truyền vì MainActivity tự observe DataStore
                    )
                }

                // ── Transactions ──────────────────────────────────────────────
                composable("transaction/add") {
                    AddEditTransactionScreen(
                        onBack = { navController.popBackStack() },
                        onSaveSuccess = { navController.popBackStack() }
                    )
                }

                composable(
                    route = "transaction/edit/{transactionId}",
                    arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
                ) { backStack ->
                    val id = backStack.arguments?.getString("transactionId")
                    AddEditTransactionScreen(
                        transactionId = id,
                        onBack = { navController.popBackStack() },
                        onSaveSuccess = { navController.popBackStack() }
                    )
                }

                composable("transaction/history") {
                    TransactionHistoryScreen(
                        onBack = { navController.popBackStack() },
                        onTransactionClick = { id -> navController.navigate("transaction/edit/$id") }
                    )
                }

                // ── Budget ────────────────────────────────────────────────────
                composable("budget") {
                    BudgetScreen(onBack = { navController.popBackStack() })
                }

                // ── Scanner ───────────────────────────────────────────────────
                composable("scanner") {
                    ScannerScreen(
                        onBack = { navController.popBackStack() },
                        onSaveSuccess = { navController.popBackStack() }
                    )
                }

                // ── Chatbot ───────────────────────────────────────────────────
                composable("chatbot") {
                    ChatbotScreen(onBack = { navController.popBackStack() })
                }

                // ── Notifications ─────────────────────────────────────────────
                composable("notifications") {
                    NotificationScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}