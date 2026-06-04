package com.example.myapplication.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.TransactionResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    onNavigateToTransactions: () -> Unit = {},
    onNavigateToBudget: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onTransactionClick: (String) -> Unit = {},
    viewModel: DashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dashboard = uiState.dashboard
    
    // Reload whenever the screen is resumed (e.g. returning from AddTransaction)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    
    // Get currency setting
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val balance      = dashboard?.totalBalance?.toLong() ?: 0L
    val totalIncome  = dashboard?.monthlyIncome?.toLong()  ?: 0L
    val totalExpense = dashboard?.monthlyExpense?.toLong() ?: 0L

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF6C5CE7), Color(0xFF00CEC9))
                                )
                            )
                            .padding(horizontal = 20.dp)
                            .padding(top = 52.dp, bottom = 96.dp)
                    ) {
                        DashboardHeader(
                            userName          = uiState.fullName.ifBlank { L.s("profile") },
                            email             = uiState.email,
                            balance           = balance,
                            totalIncome       = totalIncome,
                            totalExpense      = totalExpense,
                            isLoading         = uiState.isLoading,
                            currency          = currency,
                            unreadNotificationsCount = uiState.unreadNotificationsCount,
                            onNotificationClick = onNavigateToNotifications
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 90.dp)
                            .padding(horizontal = 20.dp)
                    ) {
                        QuickActionsRow(
                            onBudgetClick = onNavigateToBudget,
                            onHistoryClick = onNavigateToTransactions
                        )
                    }
                }
                Spacer(modifier = Modifier.height(90.dp))
            }

            // Active budgets / goals chip row
            if (dashboard != null) {
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoChip("${dashboard.activeBudgets} ${L.s("budgets")}", Income, if (isSystemInDarkTheme()) Income.copy(alpha = 0.15f) else IncomeLight)
                        InfoChip("${dashboard.activeGoals} ${L.s("goals")}", Expense, if (isSystemInDarkTheme()) Expense.copy(alpha = 0.15f) else ExpenseLight)
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title        = L.s("recent_tx")
                    )
                }
            }

            if (uiState.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().height(120.dp).padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (uiState.recentTransactions.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        EmptyState(icon = Icons.Default.AccountBalanceWallet, title = L.s("no_tx"), subtitle = "+ để thêm")
                    }
                }
            } else {
                items(uiState.recentTransactions) { tx ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        TransactionApiRow(transaction = tx, currency = currency, onClick = { onTransactionClick(tx.id.toString()) })
                    }
                }
            }

            item { Spacer(Modifier.height(88.dp)) }
        }

        // Floating Chatbot Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF74B9FF), Color(0xFF6C5CE7))
                    )
                )
                .clickable(onClick = onNavigateToChatbot),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = "AI Chatbot",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun InfoChip(text: String, color: Color, backgroundColor: Color) {
    Box(
        modifier = Modifier
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = color,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    userName: String,
    email: String,
    balance: Long,
    totalIncome: Long,
    totalExpense: Long,
    isLoading: Boolean,
    currency: String,
    unreadNotificationsCount: Int,
    onNotificationClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (userName.isNotEmpty()) userName.first().toString() else "U",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Column {
                    Text(
                        text = "Xin chào 👋",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (email.isNotEmpty()) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Thông báo",
                        tint = Color.White
                    )
                    if (unreadNotificationsCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                                .align(Alignment.TopEnd)
                                .border(1.5.dp, Color(0xFF6C5CE7), CircleShape)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TỔNG SỐ DƯ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            )
            Spacer(Modifier.height(4.dp))
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(32.dp),
                    strokeWidth = 3.dp
                )
            } else {
                val formattedBalance = formatAmountFull(balance, currency)
                val annotatedBalance = buildAnnotatedString {
                    val spaceIndex = formattedBalance.lastIndexOf(" ")
                    if (spaceIndex != -1) {
                        append(formattedBalance.substring(0, spaceIndex + 1))
                        withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline)) {
                            append(formattedBalance.substring(spaceIndex + 1))
                        }
                    } else {
                        append(formattedBalance)
                    }
                }
                Text(
                    text = annotatedBalance,
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryCard(
                label = "THU NHẬP",
                amount = totalIncome,
                icon = Icons.Default.TrendingUp,
                iconColor = Color(0xFF55E6C1),
                currency = currency,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                label = "CHI TIÊU",
                amount = totalExpense,
                icon = Icons.Default.TrendingDown,
                iconColor = Color(0xFFFF7675),
                currency = currency,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    amount: Long,
    icon: ImageVector,
    iconColor: Color,
    currency: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                
                val formattedAmount = formatAmountFull(amount, currency)
                val annotatedAmount = buildAnnotatedString {
                    val spaceIndex = formattedAmount.lastIndexOf(" ")
                    if (spaceIndex != -1) {
                        append(formattedAmount.substring(0, spaceIndex + 1))
                        withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline)) {
                            append(formattedAmount.substring(spaceIndex + 1))
                        }
                    } else {
                        append(formattedAmount)
                    }
                }
                
                Text(
                    text = annotatedAmount,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onBudgetClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuickActionCardNew(
            title = "Ngân sách",
            description = "Kiểm soát chi tiêu tháng này",
            actionText = "Xem ngay",
            icon = Icons.Default.AccountBalanceWallet,
            iconBgColor = Color(0xFF6C5CE7),
            modifier = Modifier.weight(1f),
            onClick = onBudgetClick
        )
        QuickActionCardNew(
            title = "Lịch sử",
            description = "Toàn bộ giao dịch của bạn",
            actionText = "Xem ngay",
            icon = Icons.Default.History,
            iconBgColor = Color(0xFF00CEC9),
            modifier = Modifier.weight(1f),
            onClick = onHistoryClick
        )
    }
}

@Composable
private fun QuickActionCardNew(
    title: String,
    description: String,
    actionText: String,
    icon: ImageVector,
    iconBgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val iconBrush = if (title == "Ngân sách") {
        Brush.verticalGradient(listOf(Color(0xFF8C7CEE), Color(0xFF6C5CE7)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF74B9FF), Color(0xFF00CEC9)))
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF2D2B55),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF8C8AAA),
                        fontSize = 12.sp
                    ),
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = iconBgColor,
                        fontWeight = FontWeight.Bold
                    )
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = iconBgColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
