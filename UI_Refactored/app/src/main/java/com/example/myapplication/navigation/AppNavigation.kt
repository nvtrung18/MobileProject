package com.example.myapplication.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.components.AppBottomNavBar
import com.example.myapplication.ui.screens.auth.LoginScreen
import com.example.myapplication.ui.screens.auth.RegisterScreen
import com.example.myapplication.ui.screens.budget.BudgetDetailScreen
import com.example.myapplication.ui.screens.budget.BudgetScreen
import com.example.myapplication.ui.screens.budget.BudgetViewModel
import com.example.myapplication.ui.screens.chatbot.ChatbotScreen
import com.example.myapplication.ui.screens.dashboard.DashboardScreen
import com.example.myapplication.ui.screens.notification.NotificationScreen
import com.example.myapplication.ui.screens.report.ReportScreen
import com.example.myapplication.ui.screens.saving.SavingGoalDetailScreen
import com.example.myapplication.ui.screens.saving.SavingGoalScreen
import com.example.myapplication.ui.screens.saving.SavingsGoalViewModel
import com.example.myapplication.ui.screens.scanner.ScannerScreen
import com.example.myapplication.ui.screens.settings.ChangePasswordScreen
import com.example.myapplication.ui.screens.settings.EditProfileScreen
import com.example.myapplication.ui.screens.settings.SettingsScreen
import com.example.myapplication.ui.screens.transaction.AddEditTransactionScreen
import com.example.myapplication.ui.screens.transaction.TransactionHistoryScreen

// Screens that show bottom nav bar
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
                    onAddTransaction = {
                        navController.navigate("transaction/add")
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(if (showBottomBar) innerPadding else androidx.compose.foundation.layout.PaddingValues())) {
            NavHost(
                navController = navController,
                startDestination = "login"
            ) {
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

                composable("budget") { entry ->
                    val parentEntry = remember(entry) { navController.getBackStackEntry("dashboard") }
                    val vm: BudgetViewModel = viewModel(parentEntry)
                    BudgetScreen(
                        onBack = { navController.popBackStack() },
                        onNavigateToDetail = { id ->
                            if (id == null) navController.navigate("budget/add")
                            else navController.navigate("budget/edit/$id")
                        },
                        viewModel = vm
                    )
                }

                composable("budget/add") { entry ->
                    val parentEntry = remember(entry) { navController.getBackStackEntry("dashboard") }
                    val vm: BudgetViewModel = viewModel(parentEntry)
                    BudgetDetailScreen(
                        budgetId = null,
                        onBack = { navController.popBackStack() },
                        viewModel = vm
                    )
                }

                composable(
                    route = "budget/edit/{budgetId}",
                    arguments = listOf(navArgument("budgetId") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("budgetId") ?: 0L
                    val parentEntry = remember(entry) { navController.getBackStackEntry("dashboard") }
                    val vm: BudgetViewModel = viewModel(parentEntry)
                    BudgetDetailScreen(
                        budgetId = id,
                        onBack = { navController.popBackStack() },
                        viewModel = vm
                    )
                }

                composable("saving") { entry ->
                    val parentEntry = remember(entry) { navController.getBackStackEntry("dashboard") }
                    val vm: SavingsGoalViewModel = viewModel(parentEntry)
                    SavingGoalScreen(
                        onBack = { navController.popBackStack() },
                        onNavigateToDetail = { id -> navController.navigate("saving/detail/$id") },
                        viewModel = vm
                    )
                }

                composable(
                    route = "saving/detail/{goalId}",
                    arguments = listOf(navArgument("goalId") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("goalId") ?: 0L
                    val parentEntry = remember(entry) { navController.getBackStackEntry("dashboard") }
                    val vm: SavingsGoalViewModel = viewModel(parentEntry)
                    SavingGoalDetailScreen(
                        goalId = id,
                        onBack = { navController.popBackStack() },
                        viewModel = vm
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToProfile = { navController.navigate("settings/profile") },
                        onNavigateToPassword = { navController.navigate("settings/password") }
                    )
                }

                composable("settings/profile") {
                    EditProfileScreen(onBack = { navController.popBackStack() })
                }

                composable("settings/password") {
                    ChangePasswordScreen(onBack = { navController.popBackStack() })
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