package com.example.myapplication.ui.screens.transaction

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.ui.theme.Expense
import com.example.myapplication.ui.theme.ExpenseLight
import com.example.myapplication.ui.theme.Income
import com.example.myapplication.ui.theme.IncomeLight
import com.example.myapplication.ui.theme.Primary

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/transaction/AddEditTransactionScreen.kt
 *
 * Màn hình thêm mới hoặc chỉnh sửa giao dịch.
 * transactionId == null => Thêm mới
 * transactionId != null => Chỉnh sửa
 * API: POST /api/Transactions/Create | PUT /api/Transactions/Update | DELETE /api/Transactions/Delete
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: String? = null,
    onBack: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    viewModel: AddTransactionViewModel = viewModel()
) {
    val uiLoading by viewModel.isLoading.collectAsState()
    val isEdit = transactionId != null

    var isExpense by remember { mutableStateOf(true) }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(defaultCategories[0]) }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("15/11/2025") }
    var isLoading by remember { mutableStateOf(false) }
    val isActuallyLoading = isLoading || uiLoading
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf("") }

    // Pre-fill nếu là edit
    LaunchedEffect(transactionId) {
        if (isEdit) {
            // TODO: load data từ API /api/Transactions/GetAll filtered by id
            amount = "50000"
            note = "Mua cà phê sáng"
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Chỉnh sửa giao dịch" else "Thêm giao dịch",
                onBackClick = onBack,
                actions = {
                    if (isEdit) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Xóa",
                                tint = Expense
                            )
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Type toggle ───────────────────────────────────────────────────
            TypeToggle(
                isExpense = isExpense,
                onToggle = { isExpense = it }
            )

            // ── Amount input ──────────────────────────────────────────────────
            AmountInputSection(
                amount = amount,
                onAmountChange = {
                    amount = it.filter { c -> c.isDigit() }
                    amountError = ""
                },
                isExpense = isExpense,
                error = amountError
            )

            // ── Category selector ─────────────────────────────────────────────
            AppCard {
                Text(
                    text = "Chọn danh mục".tr,
                    style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(200.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(defaultCategories) { cat ->
                        CategoryGridItem(
                            category = cat,
                            isSelected = selectedCategory.id == cat.id,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }

            // ── Note & Date ───────────────────────────────────────────────────
            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Nhập ghi chú...".tr,
                        leadingIcon = Icons.Default.Notes,
                        singleLine = false
                    )
                    // Date row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Ngày giao dịch".tr,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                                Text(
                                    text = date,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Buttons ───────────────────────────────────────────────────────
            if (isEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton(
                        text = "Lưu".tr,
                        onClick = {
                            if (validateAmount(amount).also { amountError = it }.isEmpty()) {
                                viewModel.saveTransaction(
                                    id = transactionId,
                                    amount = amount.toLong(),
                                    note = note,
                                    categoryId = selectedCategory.id,
                                    isExpense = isExpense,
                                    onSuccess = onSaveSuccess
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        isLoading = isActuallyLoading
                    )
                    OutlineButton(
                        text = "Xóa".tr,
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f),
                        color = Expense
                    )
                }
            } else {
                PrimaryButton(
                    text = "Lưu giao dịch".tr,
                    onClick = {
                        if (validateAmount(amount).also { amountError = it }.isEmpty()) {
                            viewModel.saveTransaction(
                                amount = amount.toLong(),
                                note = note,
                                categoryId = selectedCategory.id,
                                isExpense = isExpense,
                                onSuccess = onSaveSuccess
                            )
                        }
                    },
                    isLoading = isActuallyLoading
                )
            }

            Spacer(Modifier.height(20.dp))
        }

        LoadingOverlay(isVisible = isLoading)
    }

    // ── Delete confirm dialog ─────────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Expense, modifier = Modifier.size(32.dp))
            },
            title = { Text("Xóa giao dịch?".tr, style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Bạn không thể hoàn tác hành động này.".tr, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    if (transactionId != null) {
                        viewModel.deleteTransaction(transactionId, onDeleted = onBack)
                    }
                }) {
                    Text("Xóa".tr, color = Expense, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Hủy".tr)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

private fun validateAmount(amount: String): String {
    return when {
        amount.isEmpty() -> "Vui lòng nhập số tiền"
        amount.toLongOrNull() == null -> "Số tiền không hợp lệ"
        amount.toLong() <= 0 -> "Vui lòng nhập số tiền hợp lệ"
        amount.toLong() > 999_999_999_999 -> "Số tiền không hợp lệ"
        else -> ""
    }
}

@Composable
private fun TypeToggle(isExpense: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        TypeTab(text = "Chi tiêu".tr, isSelected = isExpense, color = Expense, onClick = { onToggle(true) }, modifier = Modifier.weight(1f))
        TypeTab(text = "Thu nhập".tr, isSelected = !isExpense, color = Income, onClick = { onToggle(false) }, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TypeTab(
    text: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (isSelected) color else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun AmountInputSection(
    amount: String,
    onAmountChange: (String) -> Unit,
    isExpense: Boolean,
    error: String
) {
    AppCard(backgroundColor = if (isExpense) ExpenseLight else IncomeLight) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Số tiền".tr,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isExpense) Expense else Income
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (amount.isNotEmpty()) formatCurrencyFull(amount.toLongOrNull() ?: 0)
                    else "0 đ",
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = if (isExpense) Expense else Income,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Nhập số tiền...".tr, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                isError = error.isNotEmpty(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isExpense) Expense else Income,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.White.copy(alpha = 0.7f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f)
                ),
                suffix = { Text("đ", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) }
            )
            if (error.isNotEmpty()) {
                Text(text = error, style = MaterialTheme.typography.bodySmall, color = Expense)
            }
        }
    }
}

@Composable
private fun CategoryGridItem(
    category: CategoryInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) category.color else category.color.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = category.emoji, fontSize = 22.sp)
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) Color.White else category.color,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}