package com.example.myapplication.ui.screens.transaction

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.CategoryInfo
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.formatCurrency
import com.example.myapplication.ui.components.tr
import com.example.myapplication.ui.screens.dashboard.TransactionItem
import com.example.myapplication.ui.screens.dashboard.TransactionRow

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/transaction/TransactionHistoryScreen.kt
 *
 * Màn hình danh sách tất cả giao dịch với tìm kiếm và lọc.
 * API: GET /api/Transactions/GetAll
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit = {},
    onTransactionClick: (String) -> Unit = {},
    viewModel: TransactionHistoryViewModel = viewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(0) } // 0=Tất cả, 1=Thu nhập, 2=Chi tiêu

    val filters = listOf("Tất cả", "Thu nhập", "Chi tiêu")

    val mappedTransactions = transactions.map { tx ->
        val category = categories.find { it.id == tx.categoryId }
        TransactionItem(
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
            date = "15/11/2025", // TODO: Format actual date
            isExpense = tx.isExpense
        )
    }

    val filteredTransactions = mappedTransactions.filter { tx ->
        val matchesSearch = searchQuery.isEmpty() ||
                tx.note.contains(searchQuery, ignoreCase = true) ||
                tx.category.name.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            1 -> !tx.isExpense
            2 -> tx.isExpense
            else -> true
        }
        matchesSearch && matchesFilter
    }

    // Group by date
    val grouped = filteredTransactions.groupBy { it.date }

    Scaffold(
        topBar = {
            AppTopBar(title = "Tất cả giao dịch".tr, onBackClick = onBack)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Summary row ───────────────────────────────────────────────────
            val totalIncome = filteredTransactions.filter { !it.isExpense }.sumOf { it.amount }
            val totalExpense = filteredTransactions.filter { it.isExpense }.sumOf { it.amount }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryChip(label = "Thu nhập".tr, amount = totalIncome, color = Income, modifier = Modifier.weight(1f))
                SummaryChip(label = "Chi tiêu".tr, amount = totalExpense, color = Expense, modifier = Modifier.weight(1f))
            }

            // ── Search ────────────────────────────────────────────────────────
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = { Text("Tìm kiếm giao dịch...".tr, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )

            Spacer(Modifier.height(12.dp))

            // ── Filter tabs ───────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedFilter == index,
                        onClick = { selectedFilter = index },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary,
                            selectedLabelColor = Color.White,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = Primary,
                            enabled = true,
                            selected = selectedFilter == index
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── List ─────────────────────────────────────────────────────────
            if (filteredTransactions.isEmpty()) {
                EmptyState(
                    emoji = "🔍",
                    title = "Không tìm thấy".tr,
                    subtitle = "Thử tìm với từ khóa khác".tr,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    grouped.forEach { (date, transactions) ->
                        item {
                            Text(
                                text = date,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(transactions) { tx ->
                            TransactionRow(transaction = tx, onClick = { onTransactionClick(tx.id) })
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(
    label: String,
    amount: Long,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = color))
            Text(
                text = formatCurrency(amount),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}