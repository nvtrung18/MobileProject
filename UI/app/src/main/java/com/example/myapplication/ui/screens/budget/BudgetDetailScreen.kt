package com.example.myapplication.ui.screens.budget

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L
import com.example.myapplication.data.network.model.CategoryResponse

@Composable
fun BudgetDetailScreen(
    budgetId: Long? = null,
    onBack: () -> Unit,
    viewModel: BudgetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val budget = uiState.budgets.find { it.id == budgetId }
    val status = budgetId?.let { uiState.statusMap[it] }

    var selectedCategoryId by remember(budget) { mutableStateOf(budget?.categoryId) }
    var amountText by remember(budget) { mutableStateOf(budget?.limitAmount?.toLong()?.toString() ?: "") }
    var nameText by remember(budget) { mutableStateOf(budget?.name ?: "") }
    
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val isEdit = budgetId != null

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) (if (L.isVi()) "Chỉnh sửa ngân sách" else "Edit Budget")
                        else (if (L.isVi()) "Thêm ngân sách" else "Add Budget"),
                onBackClick = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ── Top Summary Card (Edit Mode) ──────────────────────────────────
            if (isEdit && budget != null && status != null) {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primary.copy(0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(categoryEmojiFor(budget.categoryName ?: ""), fontSize = 24.sp)
                        }
                        Column {
                            Text(budget.name ?: budget.categoryName ?: "", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "${formatAmountFull(status.spentAmount.toLong(), currency)} / ${formatAmountFull(budget.limitAmount.toLong(), currency)}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { (status.percentUsed / 100).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (status.percentUsed > 100) Expense else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${status.percentUsed.toInt()}% đã dùng",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            // ── Input Fields ──────────────────────────────────────────────────
            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Budget Name
                    Text(
                        if (L.isVi()) "Tên ngân sách" else "Budget name",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    AppTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        placeholder = if (L.isVi()) "Ví dụ: Ăn uống, Tiền chợ..." else "e.g. Food, Groceries...",
                        leadingIcon = Icons.Default.Edit
                    )

                    // Budget Amount
                    Text(
                        if (isEdit) (if (L.isVi()) "Cập nhật tổng ngân sách (VND)" else "Update total budget (VND)")
                        else (if (L.isVi()) "Số tiền cho ngân sách" else "Budget amount"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    
                    AppTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        placeholder = if (L.isVi()) "Tổng ngân sách (đ)" else "Total budget (đ)",
                        leadingIcon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            // ── Category Selector ─────────────────────────────────────────────
            if (!isEdit) {
                Text(
                    if (L.isVi()) "Chọn biểu tượng" else "Select category",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(300.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.categories) { cat ->
                        val isSelected = selectedCategoryId == cat.id
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(0.1f) else MaterialTheme.colorScheme.surface)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.1f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { 
                                    selectedCategoryId = cat.id 
                                    if (nameText.isEmpty()) nameText = cat.name
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(categoryEmojiFor(cat.name), fontSize = 28.sp)
                                Text(cat.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // ── Actions ───────────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = if (isEdit) (if (L.isVi()) "Lưu thay đổi" else "Save changes")
                           else (if (L.isVi()) "Tạo ngân sách" else "Create budget"),
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            if (isEdit) {
                                viewModel.update(budgetId!!, amt, budget?.categoryId, nameText.ifEmpty { null })
                            } else {
                                if (selectedCategoryId != null) {
                                    viewModel.create(amt, selectedCategoryId, nameText.ifEmpty { null })
                                }
                            }
                            onBack()
                        }
                    }
                )

                if (isEdit) {
                    Button(
                        onClick = {
                            viewModel.delete(budgetId!!)
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Expense),
                        border = BorderStroke(1.dp, Expense.copy(0.3f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (L.isVi()) "Xoá ngân sách" else "Delete budget")
                    }
                } else {
                    OutlineButton(
                        text = if (L.isVi()) "Huỷ" else "Cancel",
                        onClick = onBack
                    )
                }
            }
            
            Spacer(Modifier.height(40.dp))
        }
    }
}

// Reuse or duplicate helper
private fun categoryEmojiFor(name: String) = when {
    name.contains("Ăn") || name.contains("Food") -> "🍜"
    name.contains("Nhà") || name.contains("Home") || name.contains("Housing") -> "🏠"
    name.contains("Xe") || name.contains("Đi lại") || name.contains("Transport") -> "🚗"
    name.contains("Mua sắm") || name.contains("Shopping") -> "🛍️"
    name.contains("Y tế") || name.contains("Health") -> "🏥"
    name.contains("Giải trí") || name.contains("Entertainment") -> "🎮"
    name.contains("Hóa đơn") || name.contains("Bill") -> "💡"
    name.contains("Giáo dục") || name.contains("Education") -> "📚"
    name.contains("Phim") || name.contains("Movie") -> "🎬"
    else -> "💳"
}
