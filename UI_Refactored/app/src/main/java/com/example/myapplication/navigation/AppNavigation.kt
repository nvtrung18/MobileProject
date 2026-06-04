package com.example.myapplication.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
private val bottomNavRoutes = setOf("dashboard", "report", "saving", "settings", "transaction/add")

@Composable
fun AppNavigation(navController: NavHostController) {
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    val showBottomBar = currentRoute in bottomNavRoutes
    var showAddTransactionSheet by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavBar(
                    currentRoute = currentRoute ?: "dashboard",
                    onNavigate = { route ->
                        if (currentRoute == "transaction/add" || currentRoute == "scanner") {
                            navController.popBackStack()
                        }
                        navController.navigate(route) {
                            popUpTo("dashboard") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddTransaction = {
                        showAddTransactionSheet = true
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp
                )
        ) {
            NavHost(
                navController = navController,
                startDestination = "login",
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                }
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
                composable(
                    route = "dashboard",
                    enterTransition = { fadeIn(tween(150)) },
                    exitTransition = { fadeOut(tween(150)) },
                    popEnterTransition = { fadeIn(tween(150)) },
                    popExitTransition = { fadeOut(tween(150)) }
                ) {
                    DashboardScreen(
                        onNavigateToTransactions = { navController.navigate("transaction/history") },
                        onNavigateToBudget = { navController.navigate("budget") },
                        onNavigateToScanner = { navController.navigate("scanner") },
                        onNavigateToChatbot = { navController.navigate("chatbot") },
                        onNavigateToNotifications = { navController.navigate("notifications") },
                        onTransactionClick = { id -> navController.navigate("transaction/edit/$id") }
                    )
                }

                composable(
                    route = "report",
                    enterTransition = { fadeIn(tween(150)) },
                    exitTransition = { fadeOut(tween(150)) },
                    popEnterTransition = { fadeIn(tween(150)) },
                    popExitTransition = { fadeOut(tween(150)) }
                ) {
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

                composable(
                    route = "saving",
                    enterTransition = { fadeIn(tween(150)) },
                    exitTransition = { fadeOut(tween(150)) },
                    popEnterTransition = { fadeIn(tween(150)) },
                    popExitTransition = { fadeOut(tween(150)) }
                ) { entry ->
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

                composable(
                    route = "settings",
                    enterTransition = { fadeIn(tween(150)) },
                    exitTransition = { fadeOut(tween(150)) },
                    popEnterTransition = { fadeIn(tween(150)) },
                    popExitTransition = { fadeOut(tween(150)) }
                ) {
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
                composable(
                    route = "scanner",
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Up,
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(300))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    }
                ) {
                    ScannerScreen(
                        onBack = { navController.popBackStack() },
                        onSaveSuccess = { navController.popBackStack() }
                    )
                }

                // ── Chatbot ───────────────────────────────────────────────────
                composable(
                    route = "chatbot",
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Up,
                            animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(300))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                            animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    }
                ) {
                    ChatbotScreen(onBack = { navController.popBackStack() })
                }

                // ── Notifications ─────────────────────────────────────────────
                composable("notifications") {
                    NotificationScreen(onBack = { navController.popBackStack() })
                }
            }
        }
        if (showAddTransactionSheet) {
            AddTransactionBottomSheet(
                onDismiss = { showAddTransactionSheet = false },
                onManualClick = {
                    showAddTransactionSheet = false
                    navController.navigate("transaction/add")
                },
                onScanClick = {
                    showAddTransactionSheet = false
                    navController.navigate("scanner")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTransactionBottomSheet(
    onDismiss: () -> Unit,
    onManualClick: () -> Unit,
    onScanClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Thêm giao dịch",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = "Chọn phương thức nhập liệu",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onManualClick() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = BorderStroke(1.dp, Color(0xFFE9ECEF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE8EAF6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFF3F51B5),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Nhập thủ công",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "Tự điền thông tin giao dịch",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onScanClick() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                    border = BorderStroke(1.dp, Color(0xFFE9ECEF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0F7FA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusWeak,
                                contentDescription = null,
                                tint = Color(0xFF00BCD4),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Quét hóa đơn",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "Nhận diện tự động qua camera",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(
                    text = "Huỷ bỏ",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}