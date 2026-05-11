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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.TransactionResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.entity.TransactionEntity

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

    val balance      = dashboard?.monthlyBalance?.toLong() ?: 0L
    val totalIncome  = dashboard?.monthlyIncome?.toLong()  ?: 0L
    val totalExpense = dashboard?.monthlyExpense?.toLong() ?: 0L

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        DashboardHeader(
            userName          = uiState.fullName.ifBlank { "Bạn" },
            balance           = balance,
            totalIncome       = totalIncome,
            totalExpense      = totalExpense,
            isLoading         = uiState.isLoading,
            onNotificationClick = onNavigateToNotifications
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                QuickActionsRow(
                    onScanClick    = onNavigateToScanner,
                    onChatbotClick = onNavigateToChatbot,
                    onBudgetClick  = onNavigateToBudget
                )
            }

            // Active budgets / goals chip row
            if (dashboard != null) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoChip("💰 ${dashboard.activeBudgets} ngân sách", Primary)
                        InfoChip("🎯 ${dashboard.activeGoals} mục tiêu", Income)
                    }
                }
            }

            item {
                SectionHeader(
                    title        = "Giao dịch gần đây",
                    actionText   = "Xem tất cả",
                    onActionClick = onNavigateToTransactions
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
            } else if (uiState.recentTransactions.isEmpty()) {
                item {
                    EmptyState(emoji = "💸", title = "Chưa có giao dịch", subtitle = "Nhấn + để thêm giao dịch đầu tiên")
                }
            } else {
                items(uiState.recentTransactions) { tx ->
                    TransactionApiRow(transaction = tx, onClick = { onTransactionClick(tx.id.toString()) })
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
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
    onNotificationClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(brush = Brush.verticalGradient(colors = listOf(Primary, PrimaryLight)))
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
                        Text("Xin chào 👋", style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)))
                        Text(userName.split(" ").last(), style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                    }
                }
                IconButton(onClick = onNotificationClick, modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
                    Icon(imageVector = Icons.Outlined.Notifications, contentDescription = "Thông báo", tint = Color.White)
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Số dư tháng này", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f)))
                Spacer(Modifier.height(4.dp))
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
                } else {
                    Text(formatVNDFull(balance), style = MaterialTheme.typography.displayMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }
            }

            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.15f)).padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                SummaryItem("Thu nhập", totalIncome, Icons.Default.ArrowUpward, Income)
                Divider(modifier = Modifier.width(1.dp).height(40.dp), color = Color.White.copy(alpha = 0.3f))
                SummaryItem("Chi tiêu", totalExpense, Icons.Default.ArrowDownward, Color(0xFFFFB3A0))
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, amount: Long, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)))
        }
        Text(formatVND(amount), style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun QuickActionsRow(onScanClick: () -> Unit, onChatbotClick: () -> Unit, onBudgetClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickActionCard("📷", "Quét hoá đơn", CatTransport, Modifier.weight(1f), onScanClick)
        QuickActionCard("🤖", "AI hỗ trợ",    Primary,      Modifier.weight(1f), onChatbotClick)
        QuickActionCard("💰", "Ngân sách",     Income,       Modifier.weight(1f), onBudgetClick)
    }
}

@Composable
private fun QuickActionCard(emoji: String, label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.1f)).clickable(onClick = onClick).padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 20.sp)
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Transaction row using the real API model */
@Composable
fun TransactionApiRow(transaction: TransactionResponse, onClick: () -> Unit) {
    val isExpense = transaction.type == "EXPENSE"
    val emoji     = categoryEmojiForName(transaction.categoryName)
    val color     = if (isExpense) Expense.copy(alpha = 0.12f) else Income.copy(alpha = 0.12f)
    val dateLabel = try {
        val ld = LocalDate.parse(transaction.transactionDate)
        val today = LocalDate.now()
        when {
            ld == today            -> "Hôm nay"
            ld == today.minusDays(1) -> "Hôm qua"
            else -> ld.format(DateTimeFormatter.ofPattern("dd/MM"))
        }
    } catch (_: Exception) { transaction.transactionDate }

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(color), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 20.sp)
            }
            Column {
                Text(transaction.categoryName ?: "Khác", style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Medium))
                Text(transaction.note ?: "—", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isExpense) "-" else "+"} ${formatVND(transaction.amount.toLong())}",
                style = MaterialTheme.typography.titleSmall.copy(color = if (isExpense) Expense else Income, fontWeight = FontWeight.SemiBold)
            )
            Text(dateLabel, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun categoryEmojiForName(name: String?): String = when {
    name == null             -> "💳"
    name.contains("Ăn")     -> "🍜"
    name.contains("Đi lại") || name.contains("Xe") -> "🚗"
    name.contains("Mua sắm") -> "🛍️"
    name.contains("Nhà")    -> "🏠"
    name.contains("Lương")  || name.contains("Thu") -> "💰"
    name.contains("Hóa đơn") || name.contains("Điện") -> "💡"
    name.contains("Y tế")   -> "🏥"
    name.contains("Giải trí") -> "🎮"
    else                     -> "📂"
}