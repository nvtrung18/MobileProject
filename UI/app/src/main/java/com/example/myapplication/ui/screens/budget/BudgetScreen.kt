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
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.AppTextField
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.BudgetProgressBar
import com.example.myapplication.ui.components.CategoryInfo
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.OutlineButton
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.defaultCategories
import com.example.myapplication.ui.components.formatCurrency
import com.example.myapplication.ui.components.formatCurrencyFull
import com.example.myapplication.ui.components.tr
import com.example.myapplication.ui.theme.Expense
import com.example.myapplication.ui.theme.Primary

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/budget/BudgetScreen.kt
 *
 * Màn hình quản lý ngân sách theo danh mục.
 * API: GET /api/Budgets/GetAllBudgets | POST /api/Budgets/Create
 *      PUT /api/Budgets/Update | DELETE /api/Budgets/DeleteById
 */

data class BudgetItem(
    val id: String,
    val category: CategoryInfo,
    val initialAmount: Long,
    val currentAmount: Long // đã chi
)

val mockBudgets = listOf(
    BudgetItem("1", defaultCategories[0], 2_000_000, 200_000),
    BudgetItem("2", defaultCategories[6], 5_000_000, 3_000_000)
)

@Composable
fun BudgetScreen(
    onBack: () -> Unit = {},
    viewModel: BudgetViewModel = viewModel()
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetItem?>(null) }
    val budgets by viewModel.budgets.collectAsState()

    val totalBudget = budgets.sumOf { it.initialAmount }
    val totalSpent = budgets.sumOf { it.currentAmount }

    Scaffold(
        topBar = {
            AppTopBar(title = "Ngân sách".tr, onBackClick = onBack)
        },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Summary card ──────────────────────────────────────────────────
            item {
                AppCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tổng chi tiêu tháng này".tr,
                            style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = formatCurrencyFull(totalSpent),
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = Expense,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        BudgetProgressBar(current = totalSpent, total = totalBudget, color = Primary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Đã chi: ${(totalSpent.toFloat() / totalBudget * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text("Ngân sách: ${formatCurrency(totalBudget)}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                    }
                }
            }

            // ── Budget items ──────────────────────────────────────────────────
            if (budgets.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "💰",
                        title = "Chưa có ngân sách".tr,
                        subtitle = "Nhấn 'Thêm danh mục mới' để bắt đầu".tr
                    )
                }
            } else {
                items(budgets) { budget ->
                    BudgetCard(
                        budget = budget,
                        onClick = { editingBudget = budget }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // ── Add dialog ────────────────────────────────────────────────────────────
    if (showAddDialog) {
        AddBudgetDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { cat, amount ->
                viewModel.addBudget(cat.id, amount)
                showAddDialog = false
            }
        )
    }

    // ── Edit dialog ───────────────────────────────────────────────────────────
    editingBudget?.let { budget ->
        EditBudgetDialog(
            budget = budget,
            onDismiss = { editingBudget = null },
            onSave = { newAmount ->
                viewModel.updateBudget(budget.id, budget.category.id, newAmount)
                editingBudget = null
            },
            onDelete = {
                viewModel.deleteBudget(budget.id, budget.category.id, budget.initialAmount)
                editingBudget = null
            }
        )
    }
}

@Composable
private fun BudgetCard(budget: BudgetItem, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(budget.category.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = budget.category.emoji, fontSize = 20.sp)
                }
                Text(
                    text = budget.category.name,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(budget.currentAmount),
                    style = MaterialTheme.typography.titleSmall.copy(color = Expense, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "/ ${formatCurrency(budget.initialAmount)}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        BudgetProgressBar(
            current = budget.currentAmount,
            total = budget.initialAmount,
            color = budget.category.color
        )
    }
}

@Composable
private fun AddBudgetDialog(
    onDismiss: () -> Unit,
    onConfirm: (CategoryInfo, Long) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(defaultCategories[0]) }
    var amount by remember { mutableStateOf("") }
    var budgetName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Thêm ngân sách".tr, style = MaterialTheme.typography.headlineSmall)

                // Budget name
                AppTextField(
                    value = budgetName,
                    onValueChange = { budgetName = it },
                    placeholder = "Tên ngân sách".tr,
                    leadingIcon = Icons.Default.Label
                )

                // Amount
                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền (VND)".tr,
                    leadingIcon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )

                // Category emoji picker
                Text("Chọn biểu tượng".tr, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.height(100.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(defaultCategories) { cat ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selectedCategory.id == cat.id) cat.color
                                    else cat.color.copy(alpha = 0.1f)
                                )
                                .clickable { selectedCategory = cat },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cat.emoji, fontSize = 20.sp)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton(text = "Huỷ".tr, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Tạo ngân sách".tr,
                        onClick = {
                            val amt = amount.toLongOrNull() ?: 0L
                            if (amt > 0) onConfirm(selectedCategory, amt)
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
    budget: BudgetItem,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
    onDelete: () -> Unit
) {
    var amount by remember { mutableStateOf(budget.initialAmount.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Chỉnh sửa ngân sách".tr, style = MaterialTheme.typography.headlineSmall)

                // Current status
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(budget.category.color.copy(alpha = 0.1f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = budget.category.emoji, fontSize = 24.sp)
                    Column {
                        Text(budget.category.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${formatCurrency(budget.currentAmount)} / ${formatCurrency(budget.initialAmount)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        val progress = budget.currentAmount.toFloat() / budget.initialAmount
                        Text(
                            "${(progress * 100).toInt()}% đã dùng",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }

                Text("Cập nhật tổng ngân sách (VND)".tr, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                AppTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    placeholder = "Tổng ngân sách (đ)".tr,
                    keyboardType = KeyboardType.Number
                )

                PrimaryButton(
                    text = "Lưu thay đổi".tr,
                    onClick = { onSave(amount.toLongOrNull() ?: budget.initialAmount) }
                )

                OutlineButton(
                    text = "🗑 Xoá ngân sách".tr,
                    onClick = onDelete,
                    color = Expense
                )
            }
        }
    }
}