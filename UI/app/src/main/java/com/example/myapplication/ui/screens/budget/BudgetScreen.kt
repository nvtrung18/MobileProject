package com.example.myapplication.ui.screens.budget

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.BudgetResponse
import com.example.myapplication.data.network.model.BudgetStatusResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/budget/BudgetScreen.kt
 *
 * Màn hình quản lý ngân sách theo danh mục.
 * API: GET /api/Budgets/GetAllBudgets | POST /api/Budgets/Create
 *      PUT /api/Budgets/Update | DELETE /api/Budgets/DeleteById
 */


@Composable
fun BudgetScreen(
    onBack: () -> Unit = {},
    viewModel: BudgetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog  by remember { mutableStateOf(false) }
    var editingBudget  by remember { mutableStateOf<BudgetResponse?>(null) }
    
    // Get currency setting
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val budgets    = uiState.budgets
    val statusMap  = uiState.statusMap
    val totalLimit = budgets.sumOf { it.limitAmount }
    val totalSpent = statusMap.values.sumOf { it.spentAmount }

    Scaffold(
        topBar = { AppTopBar(title = L.s("budgets"), onBackClick = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(L.s("add_tx"), style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onPrimary)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) },
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AppCard {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Tổng chi tiêu tháng này", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(
                                text = formatAmountFull(totalSpent.toLong(), currency),
                                style = MaterialTheme.typography.displaySmall.copy(color = Expense, fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.height(4.dp))
                            BudgetProgressBar(current = totalSpent.toLong(), total = totalLimit.toLong(), color = MaterialTheme.colorScheme.primary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Đã chi: ${if (totalLimit > 0) (totalSpent / totalLimit * 100).toInt() else 0}%", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text("Ngân sách: ${formatAmount(totalLimit.toLong(), currency)}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            }
                        }
                    }
                }

                if (budgets.isEmpty()) {
                    item { EmptyState(emoji = "💰", title = "Chưa có ngân sách", subtitle = "Nhấn 'Thêm danh mục mới' để bắt đầu") }
                } else {
                    items(budgets, key = { it.id }) { budget ->
                        val status = statusMap[budget.id]
                        BudgetCard(budget = budget, status = status, currency = currency, onClick = { editingBudget = budget })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // ── Add dialog ────────────────────────────────────────────────────────────
    if (showAddDialog) {
        AddBudgetDialog(
            currency = currency,
            onDismiss = { showAddDialog = false },
            onConfirm = { categoryId, amount ->
                viewModel.create(amount, categoryId)
                showAddDialog = false
            }
        )
    }

    // ── Edit dialog ───────────────────────────────────────────────────────────
    editingBudget?.let { budget ->
        EditBudgetDialog(
            budget = budget,
            status = statusMap[budget.id],
            currency = currency,
            onDismiss = { editingBudget = null },
            onSave = { newAmount ->
                viewModel.update(budget.id, newAmount, budget.categoryId)
                editingBudget = null
            },
            onDelete = {
                viewModel.delete(budget.id)
                editingBudget = null
            }
        )
    }
}

@Composable
private fun BudgetCard(budget: BudgetResponse, status: BudgetStatusResponse?, currency: String, onClick: () -> Unit) {
    val spent   = status?.spentAmount ?: 0.0
    val limit   = budget.limitAmount
    val catName = budget.categoryName ?: "Danh mục"

    AppCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = categoryEmojiFor(catName), fontSize = 20.sp)
                }
                Text(catName, style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatAmount(spent.toLong(), currency), style = MaterialTheme.typography.titleSmall.copy(color = Expense, fontWeight = FontWeight.SemiBold))
                Text("/ ${formatAmount(limit.toLong(), currency)}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
        Spacer(Modifier.height(12.dp))
        BudgetProgressBar(current = spent.toLong(), total = limit.toLong(), color = MaterialTheme.colorScheme.primary)
        if (status != null) {
            Text("${status.percentUsed.toInt()}% đã dùng · còn ${formatAmount(status.remainingAmount.toLong(), currency)}",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun categoryEmojiFor(name: String) = when {
    // Vietnamese
    name.contains("Ăn")        -> "🍜"
    name.contains("Nhà")       -> "🏠"
    name.contains("Xe") || name.contains("Đi lại") -> "🚗"
    name.contains("Mua sắm")   -> "🛍️"
    name.contains("Y tế")      -> "🏥"
    name.contains("Giải trí")  -> "🎮"
    name.contains("Lương") || name.contains("Thu nhập") -> "💰"
    name.contains("Hóa đơn") || name.contains("Điện")   -> "💡"
    name.contains("Giáo dục")  -> "📚"
    name.contains("Tiết kiệm") -> "🏷️"
    name.contains("Quà")       -> "🎁"
    name.contains("Đầu tư")    -> "📈"
    name.contains("Khác")      -> "📌"
    // English (from API) - case insensitive
    name.contains("Food", ignoreCase = true)    || name.contains("Drink", ignoreCase = true) || name.contains("Dining", ignoreCase = true) -> "🍜"
    name.contains("Transport", ignoreCase = true) || name.contains("Travel", ignoreCase = true) -> "🚗"
    name.contains("Shopping", ignoreCase = true) -> "🛍️"
    name.contains("Housing", ignoreCase = true)  || name.contains("Rent", ignoreCase = true) || name.contains("Home", ignoreCase = true) -> "🏠"
    name.contains("Salary", ignoreCase = true)   || name.contains("Income", ignoreCase = true) -> "💰"
    name.contains("Bill", ignoreCase = true)     || name.contains("Utilit", ignoreCase = true) || name.contains("Electric", ignoreCase = true) -> "💡"
    name.contains("Health", ignoreCase = true)   || name.contains("Medical", ignoreCase = true) -> "🏥"
    name.contains("Entertainment", ignoreCase = true) -> "🎮"
    name.contains("Education", ignoreCase = true) -> "📚"
    name.contains("Freelance", ignoreCase = true) -> "💼"
    name.contains("Investment", ignoreCase = true) || name.contains("Invest", ignoreCase = true) -> "📈"
    name.contains("Gift", ignoreCase = true)      -> "🎁"
    name.contains("Saving", ignoreCase = true)    -> "🏷️"
    name.contains("Other", ignoreCase = true)     -> "📌"
    else -> "💳"
}


@Composable
private fun AddBudgetDialog(
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Long?, Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(L.s("budgets"), style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface))
                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền giới hạn ($currency)",
                    leadingIcon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = L.s("save"),
                        onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (amt > 0) onConfirm(null, amt)
                        }
                    )
                    OutlineButton(text = L.s("cancel"), onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun EditBudgetDialog(
    budget: BudgetResponse,
    status: BudgetStatusResponse?,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember { mutableStateOf(budget.limitAmount.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(L.s("edit_tx"), style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface))

                if (status != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(categoryEmojiFor(budget.categoryName ?: ""), fontSize = 24.sp)
                        Column {
                            Text(budget.categoryName ?: L.s("category"), style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurface))
                            Text("${formatAmount(status.spentAmount.toLong(), currency)} / ${formatAmount(status.limitAmount.toLong(), currency)}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text("${status.percentUsed.toInt()}% ${if (L.isVi()) "đã dùng" else "used"}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    }
                }

                Text(if (L.isVi()) "Cập nhật giới hạn" else "Update limit", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = L.s("amount"),
                    keyboardType = KeyboardType.Number
                )
                PrimaryButton(text = L.s("save"), onClick = { onSave(amount.toDoubleOrNull() ?: budget.limitAmount) })
                OutlineButton(text = "🗑 ${L.s("delete")}", onClick = onDelete, color = Expense)
            }
        }
    }
}