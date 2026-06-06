package com.example.ui_emoney.ui.screens.transaction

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.data.network.model.TransactionResponse
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit = {},
    onTransactionClick: (String) -> Unit = {},
    viewModel: TransactionHistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(0) }

    val filters = listOf(L.s("all"), L.s("income"), L.s("expense"))

    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    LaunchedEffect(selectedFilter) {
        val type = when (selectedFilter) { 1 -> "INCOME"; 2 -> "EXPENSE"; else -> null }
        viewModel.load(type)
    }

    val filteredTransactions = uiState.transactions.filter { tx ->
        searchQuery.isEmpty() ||
            (tx.note ?: "").contains(searchQuery, ignoreCase = true) ||
            (tx.categoryName ?: "").contains(searchQuery, ignoreCase = true)
    }
    val sections = buildHistorySections(
        transactions = filteredTransactions,
        todayLabel = L.s("today"),
        yesterdayLabel = L.s("yesterday"),
        isVi = L.isVi()
    )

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
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryChip(
                    label = L.s("income"),
                    amount = uiState.totalIncome.toLong(),
                    isIncome = true,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
                SummaryChip(
                    label = L.s("expense"),
                    amount = uiState.totalExpense.toLong(),
                    isIncome = false,
                    currency = currency,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = { Text(L.s("search"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = L.s("cancel"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                            Text(text = label, style = MaterialTheme.typography.labelMedium)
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

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (filteredTransactions.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = L.s("no_result"),
                    subtitle = L.s("try_another"),
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEach { section ->
                        if (section.monthLabel != null) {
                            item(key = "month-${section.monthLabel}") {
                                TransactionMonthHeader(monthLabel = section.monthLabel)
                            }
                        }
                        item(key = "date-${section.date}") {
                            TransactionDateHeader(
                                dateLabel = section.dateLabel,
                                dayIncome = section.dayIncome,
                                dayExpense = section.dayExpense,
                                currency = currency
                            )
                        }
                        items(section.transactions, key = { it.id }) { tx ->
                            TransactionApiRow(
                                transaction = tx,
                                currency = currency,
                                onClick = { onTransactionClick(tx.id.toString()) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

private data class HistorySection(
    val monthLabel: String?,
    val date: String,
    val dateLabel: String,
    val transactions: List<TransactionResponse>,
    val dayIncome: Long,
    val dayExpense: Long
)

private fun buildHistorySections(
    transactions: List<TransactionResponse>,
    todayLabel: String,
    yesterdayLabel: String,
    isVi: Boolean
): List<HistorySection> {
    val grouped = transactions.groupBy { it.transactionDate }
    val sortedDates = grouped.keys.sortedDescending()
    var lastMonthKey: String? = null

    return sortedDates.map { date ->
        val txs = grouped[date].orEmpty()
        val dateObj = try { LocalDate.parse(date) } catch (_: Exception) { null }
        val monthKey = dateObj?.let { YearMonth.from(it).toString() }

        val monthLabel = if (monthKey != null && monthKey != lastMonthKey) {
            lastMonthKey = monthKey
            dateObj?.let {
                if (isVi) "Tháng ${it.monthValue}/${it.year}"
                else it.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
            }
        } else {
            if (monthKey != null) lastMonthKey = monthKey
            null
        }

        val dateLabel = when {
            dateObj == null -> date
            dateObj == LocalDate.now() -> todayLabel
            dateObj == LocalDate.now().minusDays(1) -> yesterdayLabel
            else -> dateObj.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }

        HistorySection(
            monthLabel = monthLabel,
            date = date,
            dateLabel = dateLabel,
            transactions = txs,
            dayIncome = txs.filter { it.type == "INCOME" }.sumOf { it.amount.toLong() },
            dayExpense = txs.filter { it.type == "EXPENSE" }.sumOf { it.amount.toLong() }
        )
    }
}

@Composable
private fun SummaryChip(
    label: String,
    amount: Long,
    isIncome: Boolean,
    currency: String,
    modifier: Modifier = Modifier
) {
    val accent = if (isIncome) Income else Expense
    val accentDark = if (isIncome) Color(0xFF1A9D55) else Color(0xFFCF3B2E)
    val gradient = Brush.linearGradient(
        colors = listOf(accent, accentDark),
        start = Offset(0f, 0f),
        end = Offset(280f, 120f)
    )
    val icon = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(gradient)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.95f),
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = formatAmount(amount, currency),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
