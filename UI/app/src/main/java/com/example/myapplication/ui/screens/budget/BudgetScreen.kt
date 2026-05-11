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

    val budgets    = uiState.budgets
    val statusMap  = uiState.statusMap
    val totalLimit = budgets.sumOf { it.limitAmount }
    val totalSpent = statusMap.values.sumOf { it.spentAmount }

    Scaffold(
        topBar = { AppTopBar(title = "Ngân sách", onBackClick = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Thêm danh mục mới".tr, style = MaterialTheme.typography.labelLarge.copy(color = Color.White)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                onClick = { showAddDialog = true },
                containerColor = Primary
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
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
                            Text("Tổng chi tiêu tháng này", style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary))
                            Text(
                                text = formatVNDFull(totalSpent.toLong()),
                                style = MaterialTheme.typography.displaySmall.copy(color = Expense, fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.height(4.dp))
                            BudgetProgressBar(current = totalSpent.toLong(), total = totalLimit.toLong(), color = Primary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Đã chi: ${if (totalLimit > 0) (totalSpent / totalLimit * 100).toInt() else 0}%", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                Text("Ngân sách: ${formatVND(totalLimit.toLong())}", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            }
                        }
                    }
                }

                if (budgets.isEmpty()) {
                    item { EmptyState(emoji = "💰", title = "Chưa có ngân sách", subtitle = "Nhấn 'Thêm danh mục mới' để bắt đầu") }
                } else {
                    items(budgets, key = { it.id }) { budget ->
                        val status = statusMap[budget.id]
                        BudgetCard(budget = budget, status = status, onClick = { editingBudget = budget })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    // ── Add dialog ────────────────────────────────────────────────────────────
    if (showAddDialog) {
        AddBudgetDialog(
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
private fun BudgetCard(budget: BudgetResponse, status: BudgetStatusResponse?, onClick: () -> Unit) {
    val spent   = status?.spentAmount ?: 0.0
    val limit   = budget.limitAmount
    val catName = budget.categoryName ?: "Danh mục"

    AppCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = categoryEmojiFor(catName), fontSize = 20.sp)
                }
                Text(catName, style = MaterialTheme.typography.titleMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatVND(spent.toLong()), style = MaterialTheme.typography.titleSmall.copy(color = Expense, fontWeight = FontWeight.SemiBold))
                Text("/ ${formatVND(limit.toLong())}", style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(12.dp))
        BudgetProgressBar(current = spent.toLong(), total = limit.toLong(), color = Primary)
        if (status != null) {
            Text("${status.percentUsed.toInt()}% đã dùng · còn ${formatVND(status.remainingAmount.toLong())}",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun categoryEmojiFor(name: String) = when {
    name.contains("Ăn")     -> "🍜"
    name.contains("Nhà")    -> "🏠"
    name.contains("Xe") || name.contains("Đi") -> "🚗"
    name.contains("Mua")    -> "🛍️"
    name.contains("Y tế")   -> "🏥"
    name.contains("Giải")   -> "🎮"
    else                     -> "💳"
}

@Composable
private fun AddBudgetDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long?, Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Thêm ngân sách", style = MaterialTheme.typography.headlineSmall)
                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền giới hạn (VND)",
                    leadingIcon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton(text = "Huỷ".tr, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Tạo ngân sách".tr,
                        onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (amt > 0) onConfirm(null, amt)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditBudgetDialog(
    budget: BudgetResponse,
    status: BudgetStatusResponse?,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember { mutableStateOf(budget.limitAmount.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Chỉnh sửa ngân sách", style = MaterialTheme.typography.headlineSmall)

                if (status != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Primary.copy(alpha = 0.08f)).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(categoryEmojiFor(budget.categoryName ?: ""), fontSize = 24.sp)
                        Column {
                            Text(budget.categoryName ?: "Danh mục", style = MaterialTheme.typography.titleSmall)
                            Text("${formatVND(status.spentAmount.toLong())} / ${formatVND(status.limitAmount.toLong())}", style = MaterialTheme.typography.bodySmall)
                            Text("${status.percentUsed.toInt()}% đã dùng", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        }
                    }
                }

                Text("Cập nhật giới hạn (VND)", style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary))
                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền giới hạn (đ)",
                    keyboardType = KeyboardType.Number
                )
                PrimaryButton(text = "Lưu thay đổi", onClick = { onSave(amount.toDoubleOrNull() ?: budget.limitAmount) })
                OutlineButton(text = "🗑 Xoá ngân sách", onClick = onDelete, color = Expense)
            }
        }
    }
}