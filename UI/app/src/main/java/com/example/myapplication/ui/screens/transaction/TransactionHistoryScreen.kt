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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.screens.dashboard.TransactionApiRow
import com.example.myapplication.ui.theme.*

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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery    by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(0) } // 0=Tất cả, 1=Thu nhập, 2=Chi tiêu

    val filters = listOf("Tất cả", "Thu nhập", "Chi tiêu")

    // Re-load when filter changes
    LaunchedEffect(selectedFilter) {
        val type = when (selectedFilter) { 1 -> "INCOME"; 2 -> "EXPENSE"; else -> null }
        viewModel.load(type)
    }

    val allTransactions = uiState.transactions
    val filteredTransactions = allTransactions.filter { tx ->
        searchQuery.isEmpty() ||
            (tx.note ?: "").contains(searchQuery, ignoreCase = true) ||
            (tx.categoryName ?: "").contains(searchQuery, ignoreCase = true)
    }
    val grouped = filteredTransactions.groupBy { it.transactionDate }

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
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryChip(label = "Thu nhập", amount = uiState.totalIncome.toLong(), color = Income, modifier = Modifier.weight(1f))
                SummaryChip(label = "Chi tiêu", amount = uiState.totalExpense.toLong(), color = Expense, modifier = Modifier.weight(1f))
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
            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (filteredTransactions.isEmpty()) {
                EmptyState(emoji = "🔍", title = "Không tìm thấy", subtitle = "Thử tìm với từ khóa khác", modifier = Modifier.weight(1f))
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    grouped.forEach { (date, transactions) ->
                        item {
                            Text(
                                text = date,
                                style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(transactions, key = { it.id }) { tx ->
                            TransactionApiRow(transaction = tx, onClick = { onTransactionClick(tx.id.toString()) })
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