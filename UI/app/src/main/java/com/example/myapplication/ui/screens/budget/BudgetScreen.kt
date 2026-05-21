package com.example.myapplication.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.BudgetResponse
import com.example.myapplication.data.network.model.BudgetStatusResponse
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.BudgetProgressBar
import com.example.myapplication.ui.components.formatAmountFull
import com.example.myapplication.ui.theme.Expense
import com.example.myapplication.ui.theme.Income
import com.example.myapplication.utils.L

@Composable
fun BudgetScreen(
    onBack: () -> Unit = {},
    onNavigateToDetail: (Long?) -> Unit = {},
    viewModel: BudgetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settingsStore = rememberSettingsStore()
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    val budgets = uiState.budgets
    val statusMap = uiState.statusMap
    val totalLimit = budgets.sumOf { it.limitAmount }
    val totalSpent = statusMap.values.sumOf { it.spentAmount }
    val totalRemaining = totalLimit - totalSpent

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (L.isVi()) "Ngân sách" else "Budgets",
                onBackClick = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PeriodSelector(
                    month = uiState.selectedMonth,
                    year = uiState.selectedYear,
                    onPrevious = {
                        val previousMonth = if (uiState.selectedMonth == 1) 12 else uiState.selectedMonth - 1
                        val previousYear = if (uiState.selectedMonth == 1) uiState.selectedYear - 1 else uiState.selectedYear
                        viewModel.load(previousMonth, previousYear)
                    },
                    onNext = {
                        val nextMonth = if (uiState.selectedMonth == 12) 1 else uiState.selectedMonth + 1
                        val nextYear = if (uiState.selectedMonth == 12) uiState.selectedYear + 1 else uiState.selectedYear
                        viewModel.load(nextMonth, nextYear)
                    }
                )
            }

            item {
                BudgetSummaryCard(
                    totalSpent = totalSpent,
                    totalLimit = totalLimit,
                    totalRemaining = totalRemaining,
                    currency = currency
                )
            }

            if (budgets.isEmpty()) {
                item { EmptyBudgetState() }
            }

            items(budgets, key = { it.id }) { budget ->
                BudgetCard(
                    budget = budget,
                    status = statusMap[budget.id],
                    currency = currency,
                    onClick = { onNavigateToDetail(budget.id) }
                )
            }

            item {
                AddBudgetCard(onClick = { onNavigateToDetail(null) })
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun rememberSettingsStore() =
    androidx.compose.runtime.remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }

@Composable
private fun PeriodSelector(
    month: Int,
    year: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (L.isVi()) "Tháng $month/$year" else "Month $month/$year",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    if (L.isVi()) "Ngân sách chỉ đặt giới hạn, không cộng vào số dư" else "Budgets set limits, they do not add to balance",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun BudgetSummaryCard(
    totalSpent: Double,
    totalLimit: Double,
    totalRemaining: Double,
    currency: String
) {
    val percent = if (totalLimit > 0) totalSpent / totalLimit * 100 else 0.0
    val isOver = totalLimit > 0 && totalSpent > totalLimit

    AppCard {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (L.isVi()) "Theo dõi giới hạn chi tiêu" else "Spending limit tracker",
                style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
            Text(
                text = formatAmountFull(totalSpent.toLong(), currency),
                style = MaterialTheme.typography.displaySmall.copy(
                    color = if (isOver) Expense else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )
            LinearProgressIndicator(
                progress = { (percent / 100).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isOver) Expense else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Đã chi: ${percent.toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Text(
                    "Giới hạn: ${formatAmountFull(totalLimit.toLong(), currency)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            Text(
                when {
                    totalLimit <= 0 -> "Chưa có ngân sách trong tháng này"
                    totalRemaining >= 0 -> "Còn lại: ${formatAmountFull(totalRemaining.toLong(), currency)}"
                    else -> "Vượt giới hạn: ${formatAmountFull((-totalRemaining).toLong(), currency)}"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (totalRemaining < 0) Expense else Income,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun BudgetCard(
    budget: BudgetResponse,
    status: BudgetStatusResponse?,
    currency: String,
    onClick: () -> Unit
) {
    val spent = status?.spentAmount ?: 0.0
    val limit = budget.limitAmount
    val remaining = status?.remainingAmount ?: (limit - spent).coerceAtLeast(0.0)
    val percent = status?.percentUsed ?: if (limit > 0) spent / limit * 100 else 0.0
    val isOver = spent > limit && limit > 0
    val catName = budget.name ?: budget.categoryName ?: "Danh mục"

    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = categoryEmojiFor(catName), fontSize = 20.sp)
                }
                Column {
                    Text(
                        catName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        "Tháng ${budget.month}/${budget.year}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatAmountFull(spent.toLong(), currency),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isOver) Expense else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    "/ ${formatAmountFull(limit.toLong(), currency)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        BudgetProgressBar(
            current = spent.toLong(),
            total = limit.toLong(),
            color = if (isOver) Expense else MaterialTheme.colorScheme.primary
        )
        Text(
            if (isOver) {
                "${percent.toInt()}% đã dùng · vượt ${formatAmountFull((spent - limit).toLong(), currency)}"
            } else {
                "${percent.toInt()}% đã dùng · còn ${formatAmountFull(remaining.toLong(), currency)}"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isOver) Expense else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isOver) FontWeight.SemiBold else FontWeight.Normal
            ),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun EmptyBudgetState() {
    AppCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Chưa có ngân sách", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(
                "Tạo giới hạn cho từng danh mục để app tự tính đã chi, còn lại và cảnh báo khi vượt.",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
private fun AddBudgetCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.12f), RoundedCornerShape(20.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                if (L.isVi()) "Tạo giới hạn ngân sách" else "Create budget limit",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

private fun categoryEmojiFor(name: String) = when {
    name.contains("Ăn", ignoreCase = true) || name.contains("Food", ignoreCase = true) -> "🍜"
    name.contains("Nhà", ignoreCase = true) || name.contains("Home", ignoreCase = true) -> "🏠"
    name.contains("Xe", ignoreCase = true) || name.contains("Đi lại", ignoreCase = true) || name.contains("Transport", ignoreCase = true) -> "🚗"
    name.contains("Mua sắm", ignoreCase = true) || name.contains("Shopping", ignoreCase = true) -> "🛍️"
    name.contains("Y tế", ignoreCase = true) || name.contains("Health", ignoreCase = true) -> "🏥"
    name.contains("Giải trí", ignoreCase = true) || name.contains("Entertainment", ignoreCase = true) -> "🎮"
    name.contains("Hóa đơn", ignoreCase = true) || name.contains("Bill", ignoreCase = true) || name.contains("Điện", ignoreCase = true) -> "💡"
    name.contains("Giáo dục", ignoreCase = true) || name.contains("Education", ignoreCase = true) -> "📚"
    else -> "💳"
}
