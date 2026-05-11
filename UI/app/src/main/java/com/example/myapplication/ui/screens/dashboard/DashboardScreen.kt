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
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.entity.TransactionEntity

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/dashboard/DashboardScreen.kt
 *
 * Trang chủ của ứng dụng.
 * Hiển thị: số dư tài khoản, tổng thu/chi tháng, giao dịch gần đây, nhanh
 * API: GET /api/Accounts/GetAccountByUserId, GET /api/Transactions/GetAll
 */

// ─── Mock data models (sẽ thay bằng ViewModel/API) ───────────────────────────
data class TransactionItem(
    val id: String,
    val category: CategoryInfo,
    val amount: Long,
    val note: String,
    val date: String,
    val isExpense: Boolean
)

val mockTransactions = listOf(
    TransactionItem("1", defaultCategories[0], 120_000, "Ăn trưa", "Hôm nay", true),
    TransactionItem("2", defaultCategories[7], 500_000, "Tiền điện nước", "Hôm nay", true),
    TransactionItem("3", defaultCategories[8], 5_000_000, "Lương tháng 1", "Hôm qua", false),
    TransactionItem("4", defaultCategories[1], 2_000_000, "Tiền nhà tháng 1", "Hôm qua", true),
    TransactionItem("5", defaultCategories[0], 50_000, "Mua cà phê sáng", "2 ngày trước", true),
)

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
    val transactions by viewModel.allTransactions.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val userName = "Lê Hoàng Linh"
    
    // Tính toán số dư và thu chi từ dữ liệu thật
    val totalIncome = transactions.filter { !it.isExpense }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.isExpense }.sumOf { it.amount }
    val balance = totalIncome - totalExpense // Giả sử bắt đầu từ 0 hoặc cộng thêm số dư gốc

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        DashboardHeader(
            userName = userName,
            balance = balance,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            onNotificationClick = onNavigateToNotifications
        )

        // ── Body ──────────────────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Quick actions
            item { QuickActionsRow(
                onScanClick = onNavigateToScanner,
                onChatbotClick = onNavigateToChatbot,
                onBudgetClick = onNavigateToBudget
            ) }

            // Budget overview
            item { BudgetOverviewCard(onViewAll = onNavigateToBudget) }

            // Recent transactions
            item {
                SectionHeader(
                    title = "Giao dịch gần đây".tr,
                    actionText = "Xem tất cả".tr,
                    onActionClick = onNavigateToTransactions
                )
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "💸",
                        title = "Chưa có giao dịch".tr,
                        subtitle = "Nhấn + để thêm giao dịch đầu tiên".tr
                    )
                }
            } else {
                items(transactions.take(5)) { tx ->
                    val category = categories.find { it.id == tx.categoryId }
                    val item = TransactionItem(
                        id = tx.id,
                        category = CategoryInfo(
                            id = category?.id ?: "1",
                            name = category?.name ?: "Khác",
                            emoji = category?.emoji ?: "📌",
                            color = category?.let { Color(it.colorValue.toULong()) } ?: CatOther,
                            isExpense = category?.isExpense ?: true
                        ),
                        amount = tx.amount,
                        note = tx.note,
                        date = "Hôm nay", // TODO: Format date properly
                        isExpense = tx.isExpense
                    )
                    TransactionRow(
                        transaction = item,
                        onClick = { onTransactionClick(tx.id) }
                    )
                }
            }

            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) } // bottom nav space
        }
    }
}

@Composable
private fun DashboardHeader(
    userName: String,
    balance: Long,
    totalIncome: Long,
    totalExpense: Long,
    onNotificationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Primary, PrimaryLight)
                )
            )
            .padding(horizontal = 20.dp)
            .padding(top = 52.dp, bottom = 28.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // Top row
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
                            text = userName.first().toString(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Column {
                        Text(
                            text = "Xin chào 👋".tr,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                        Text(
                            text = userName.split(" ").last(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = Accent) {
                                Text("3", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Thông báo",
                            tint = Color.White
                        )
                    }
                }
            }

            // Balance card
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Số dư hiện tại".tr,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.8f)
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatCurrencyFull(balance),
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Income / Expense summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem(
                    label = "Thu nhập".tr,
                    amount = totalIncome,
                    icon = Icons.Default.ArrowUpward,
                    color = Income
                )
                Divider(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp),
                    color = Color.White.copy(alpha = 0.3f)
                )
                SummaryItem(
                    label = "Chi tiêu".tr,
                    amount = totalExpense,
                    icon = Icons.Default.ArrowDownward,
                    color = Color(0xFFFFB3A0)
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    amount: Long,
    icon: ImageVector,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)))
        }
        Text(
            text = formatCurrency(amount),
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun QuickActionsRow(
    onScanClick: () -> Unit,
    onChatbotClick: () -> Unit,
    onBudgetClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            emoji = "📷",
            label = "Quét hoá đơn".tr,
            color = CatTransport,
            modifier = Modifier.weight(1f),
            onClick = onScanClick
        )
        QuickActionCard(
            emoji = "🤖",
            label = "AI hỗ trợ".tr,
            color = Primary,
            modifier = Modifier.weight(1f),
            onClick = onChatbotClick
        )
        QuickActionCard(
            emoji = "💰",
            label = "Ngân sách".tr,
            color = Income,
            modifier = Modifier.weight(1f),
            onClick = onBudgetClick
        )
    }
}

@Composable
private fun QuickActionCard(
    emoji: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BudgetOverviewCard(onViewAll: () -> Unit) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ngân sách tháng này".tr,
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = onViewAll, contentPadding = PaddingValues(0.dp)) {
                Text("Chi tiết".tr, color = Primary, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.height(12.dp))

        // Mini budget items
        listOf(
            Triple("Ăn uống", 200_000L, 2_000_000L),
            Triple("Nhà ở", 3_000_000L, 5_000_000L)
        ).forEach { (name, spent, total) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(80.dp))
                Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    BudgetProgressBar(current = spent, total = total)
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: TransactionItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(transaction.category.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = transaction.category.emoji, fontSize = 20.sp)
            }
            Column {
                Text(
                    text = transaction.category.name,
                    style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                )
                Text(
                    text = transaction.note.ifEmpty { "—" },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            AmountText(
                amount = transaction.amount,
                isExpense = transaction.isExpense,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = transaction.date,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}