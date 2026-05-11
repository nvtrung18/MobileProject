package com.example.myapplication.ui.screens.transaction

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.CategoryResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: String? = null,
    onBack: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    viewModel: AddEditTransactionViewModel = viewModel()
) {
    val uiState    by viewModel.uiState.collectAsStateWithLifecycle()
    val transaction by viewModel.transaction.collectAsStateWithLifecycle()
    val categories  by viewModel.categories.collectAsStateWithLifecycle()

    val isEdit = transactionId != null
    val txId   = transactionId?.toLongOrNull()

    // ── Local form state ──────────────────────────────────────────────────────
    var isExpense       by remember { mutableStateOf(true) }
    var amount          by remember { mutableStateOf("") }
    var selectedCatId   by remember { mutableStateOf<Long?>(null) }
    var note            by remember { mutableStateOf("") }
    var date            by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker  by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var amountError     by remember { mutableStateOf("") }
    var errorBanner     by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is AddEditUiState.Loading

    // ── Load existing transaction for edit ────────────────────────────────────
    LaunchedEffect(txId) {
        if (txId != null) viewModel.loadTransaction(txId)
    }

    // ── Pre-fill form once transaction is fetched ─────────────────────────────
    LaunchedEffect(transaction) {
        transaction?.let { tx ->
            amount        = tx.amount.toLong().toString()
            isExpense     = tx.type == "EXPENSE"
            note          = tx.note ?: ""
            selectedCatId = tx.categoryId
            date          = try { LocalDate.parse(tx.transactionDate) } catch (_: Exception) { LocalDate.now() }
        }
    }

    // ── Observe save / delete outcomes ────────────────────────────────────────
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is AddEditUiState.Success -> { viewModel.resetState(); onSaveSuccess() }
            is AddEditUiState.Deleted -> { viewModel.resetState(); onBack() }
            is AddEditUiState.Error   -> { errorBanner = s.message; viewModel.resetState() }
            else -> {}
        }
    }

    // ── Default selected category once list loads ─────────────────────────────
    LaunchedEffect(categories) {
        if (selectedCatId == null && categories.isNotEmpty()) {
            selectedCatId = categories.first().id
        }
    }

    val dateFormatted = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Chỉnh sửa giao dịch" else "Thêm giao dịch",
                onBackClick = onBack,
                actions = {
                    if (isEdit) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa", tint = Expense)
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
            // Error banner
            errorBanner?.let { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Expense.copy(alpha = 0.1f)).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Expense, modifier = Modifier.size(18.dp))
                    Text(msg, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                }
            }

            // ── Type toggle ───────────────────────────────────────────────────
            TypeToggle(isExpense = isExpense, onToggle = { isExpense = it })

            // ── Amount input ──────────────────────────────────────────────────
            AmountInputSection(
                amount = amount,
                onAmountChange = { amount = it.filter { c -> c.isDigit() }; amountError = "" },
                isExpense = isExpense,
                error = amountError
            )

            // ── Category selector ─────────────────────────────────────────────
            AppCard {
                Text("Chọn danh mục", style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary))
                Spacer(Modifier.height(12.dp))
                if (categories.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary, modifier = Modifier.size(24.dp))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(200.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories, key = { it.id }) { cat ->
                            CategoryGridItem(
                                category   = cat,
                                isSelected = selectedCatId == cat.id,
                                onClick    = { selectedCatId = cat.id }
                            )
                        }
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
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Ngày giao dịch", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                Text(dateFormatted, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Action buttons ────────────────────────────────────────────────
            if (isEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton(
                        text = "Lưu".tr,
                        onClick = {
                            validateAmount(amount).also { amountError = it }.let { err ->
                                if (err.isEmpty()) viewModel.save(
                                    id = txId,
                                    amount = amount.toDouble(),
                                    type = if (isExpense) "EXPENSE" else "INCOME",
                                    date = date,
                                    categoryId = selectedCatId,
                                    note = note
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
                        validateAmount(amount).also { amountError = it }.let { err ->
                            if (err.isEmpty()) viewModel.save(
                                id = null,
                                amount = amount.toDouble(),
                                type = if (isExpense) "EXPENSE" else "INCOME",
                                date = date,
                                categoryId = selectedCatId,
                                note = note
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

    // ── Date picker dialog ────────────────────────────────────────────────────
    if (showDatePicker) {
        val dpState = rememberDatePickerState(
            initialSelectedDateMillis = date.toEpochDay() * 86_400_000L
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let {
                        date = LocalDate.ofEpochDay(it / 86_400_000L)
                    }
                    showDatePicker = false
                }) { Text("Chọn") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Hủy") } }
        ) {
            DatePicker(state = dpState)
        }
    }

    // ── Delete confirm dialog ─────────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Expense, modifier = Modifier.size(32.dp)) },
            title = { Text("Xóa giao dịch?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Bạn không thể hoàn tác hành động này.", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    txId?.let { viewModel.delete(it) }
                }) {
                    Text("Xóa".tr, color = Expense, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Hủy") } },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

private fun validateAmount(amount: String): String = when {
    amount.isEmpty()                  -> "Vui lòng nhập số tiền"
    amount.toLongOrNull() == null     -> "Số tiền không hợp lệ"
    amount.toLong() <= 0              -> "Vui lòng nhập số tiền hợp lệ"
    amount.toLong() > 999_999_999_999 -> "Số tiền vượt quá giới hạn"
    else                              -> ""
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun TypeToggle(isExpense: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceVariant).padding(4.dp)) {
        TypeTab("Chi tiêu", isExpense,  Expense, { onToggle(true)  }, Modifier.weight(1f))
        TypeTab("Thu nhập", !isExpense, Income,  { onToggle(false) }, Modifier.weight(1f))
    }
}

@Composable
private fun TypeTab(text: String, isSelected: Boolean, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(13.dp)).background(if (isSelected) color else Color.Transparent)
            .clickable(onClick = onClick).padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(color = if (isSelected) Color.White else TextSecondary))
    }
}

@Composable
private fun AmountInputSection(amount: String, onAmountChange: (String) -> Unit, isExpense: Boolean, error: String) {
    AppCard(backgroundColor = if (isExpense) ExpenseLight else IncomeLight) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Số tiền", style = MaterialTheme.typography.labelMedium.copy(color = if (isExpense) Expense else Income))
            Text(
                text = if (amount.isNotEmpty()) formatVNDFull(amount.toLongOrNull() ?: 0) else "0 đ",
                style = MaterialTheme.typography.displaySmall.copy(color = if (isExpense) Expense else Income, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Nhập số tiền...", color = TextHint) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = error.isNotEmpty(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = if (isExpense) Expense else Income,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor   = Color.White.copy(alpha = 0.7f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f)
                ),
                suffix = { Text("đ", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) }
            )
            if (error.isNotEmpty()) Text(error, style = MaterialTheme.typography.bodySmall, color = Expense)
        }
    }
}

@Composable
private fun CategoryGridItem(category: CategoryResponse, isSelected: Boolean, onClick: () -> Unit) {
    // Map category name to an emoji for visual display
    val emoji = when {
        category.name.contains("Ăn")      -> "🍜"
        category.name.contains("Nhà")     -> "🏠"
        category.name.contains("Xe") || category.name.contains("Đi") -> "🚗"
        category.name.contains("Mua")     -> "🛍️"
        category.name.contains("Y tế")    -> "🏥"
        category.name.contains("Giải")    -> "🎮"
        category.name.contains("Lương") || category.name.contains("Thu") -> "💰"
        category.name.contains("Hóa đơn") || category.name.contains("Điện") -> "💡"
        else -> "📂"
    }
    val catColor = if (isSelected) Primary else Primary.copy(alpha = 0.1f)

    Column(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(catColor)
            .clickable(onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(emoji, fontSize = 22.sp)
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) Color.White else Primary,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}