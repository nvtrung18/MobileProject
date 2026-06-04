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
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L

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

    val filters = listOf(L.s("all"), L.s("income"), L.s("expense"))
    
    // Get currency setting
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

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
            AppTopBar(title = L.s("all_tx"), onBackClick = onBack)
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
                SummaryChip(label = L.s("income"), amount = uiState.totalIncome.toLong(), color = Income, currency = currency, modifier = Modifier.weight(1f))
                SummaryChip(label = L.s("expense"), amount = uiState.totalExpense.toLong(), color = Expense, currency = currency, modifier = Modifier.weight(1f))
            }

            // ── Search ────────────────────────────────────────────────────────
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = { Text(L.s("search"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = L.s("cancel"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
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
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary,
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
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (filteredTransactions.isEmpty()) {
                EmptyState(icon = Icons.Default.Search, title = L.s("no_result"), subtitle = L.s("try_another"), modifier = Modifier.weight(1f))
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    grouped.forEach { (date, transactions) ->
                        item {
                            val dateLabel = when {
                                date == java.time.LocalDate.now().toString() -> L.s("today")
                                date == java.time.LocalDate.now().minusDays(1).toString() -> L.s("yesterday")
                                else -> date
                            }
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(transactions, key = { it.id }) { tx ->
                            TransactionApiRow(transaction = tx, currency = currency, onClick = { onTransactionClick(tx.id.toString()) })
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
    currency: String,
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
                text = formatAmount(amount, currency),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}