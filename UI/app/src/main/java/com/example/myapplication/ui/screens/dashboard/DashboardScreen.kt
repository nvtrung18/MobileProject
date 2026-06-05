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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    
    // Reload whenever the screen is resumed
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
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            DashboardHeader(
                userName          = uiState.fullName.ifBlank { L.s("profile") },
                balance           = balance,
                totalIncome       = totalIncome,
                totalExpense      = totalExpense,
                isLoading         = uiState.isLoading,
                currency          = currency,
                unreadNotificationsCount = uiState.unreadNotificationsCount,
                onNotificationClick = onNavigateToNotifications
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    QuickActionsRow(
                        onBudgetClick = onNavigateToBudget,
                        onHistoryClick = onNavigateToTransactions
                    )
                }

                // Active budgets / goals chip row
                if (dashboard != null) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoChip("💰 ${dashboard.activeBudgets} ${L.s("budgets")}", MaterialTheme.colorScheme.primary)
                            InfoChip("🎯 ${dashboard.activeGoals} ${L.s("goals")}", Income)
                        }
                    }
                }

                item {
                    SectionHeader(
                        title        = L.s("recent_tx"),
                        actionText   = L.s("see_all"),
                        onActionClick = onNavigateToTransactions
                    )
                }

                if (uiState.isLoading) {
                    item {
                        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (uiState.recentTransactions.isEmpty()) {
                    item {
                        EmptyState(emoji = "💸", title = L.s("no_tx"), subtitle = "+ để thêm")
                    }
                } else {
                    items(uiState.recentTransactions) { tx ->
                        TransactionApiRow(transaction = tx, currency = currency, onClick = { onTransactionClick(tx.id.toString()) })
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }

        // Floating Chatbot Bubble (bottom-right corner, aligned with Main.png mockup)
        val chatbotGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 16.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(chatbotGradient)
                .clickable(onClick = onNavigateToChatbot),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = "Chatbot",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium.copy(color = color, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun DashboardHeader(
    userName: String,
    balance: Long,
    totalIncome: Long,
    totalExpense: Long,
    isLoading: Boolean,
    currency: String,
    unreadNotificationsCount: Int,
    onNotificationClick: () -> Unit
) {
    val headerGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF8F94FB), Color(0xFF43C6AC))
    )
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(brush = headerGradient)
            .padding(horizontal = 20.dp).padding(top = 52.dp, bottom = 28.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (userName.isNotEmpty()) userName.first().toString() else "U",
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )
                    }
                    Column {
                        Text("${L.s("welcome")}", style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)))
                        Text(userName.split(" ").last(), style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                    }
                }
                IconButton(onClick = onNotificationClick, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
                    Box {
                        Icon(imageVector = Icons.Outlined.Notifications, contentDescription = "Thông báo", tint = Color.White)
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                                    .align(Alignment.TopEnd)
                                    .border(1.5.dp, Color(0xFF8F94FB), CircleShape)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TỔNG SỐ DƯ", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
                } else {
                    Text(
                        text = "${formatAmountFull(balance, currency)} đ",
                        style = MaterialTheme.typography.displayMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.15f)).padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                SummaryItem(L.s("income"), totalIncome, Icons.Default.ArrowUpward, Income, currency)
                Divider(modifier = Modifier.width(1.dp).height(40.dp), color = Color.White.copy(alpha = 0.3f))
                SummaryItem(L.s("expense"), totalExpense, Icons.Default.ArrowDownward, Color(0xFFFFB3A0), currency)
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, amount: Long, icon: ImageVector, color: Color, currency: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)))
        }
        Text(formatAmount(amount, currency), style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun QuickActionsRow(onBudgetClick: () -> Unit, onHistoryClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DashboardActionCard(
            title = "Ngân sách",
            subtitle = "Kiểm soát chi tiêu tháng này",
            icon = Icons.Outlined.Wallet,
            iconBg = Color(0xFFA29BFE),
            modifier = Modifier.weight(1f),
            onClick = onBudgetClick
        )
        DashboardActionCard(
            title = "Lịch sử",
            subtitle = "Toàn bộ giao dịch của bạn",
            icon = Icons.Default.History,
            iconBg = Color(0xFF74B9FF),
            modifier = Modifier.weight(1f),
            onClick = onHistoryClick
        )
    }
}

@Composable
private fun DashboardActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconBg, modifier = Modifier.size(24.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 2,
                    minLines = 2
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Xem ngay",
                    style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF8F94FB), fontWeight = FontWeight.Bold)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF8F94FB),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}