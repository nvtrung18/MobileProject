package com.example.ui_emoney.ui.screens.transaction

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.data.network.model.CategoryResponse
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import com.example.ui_emoney.utils.formatMoneyInput
import com.example.ui_emoney.utils.onlyDigits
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
    
    // Get currency setting
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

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
                currency = currency,
                error = amountError
            )

            // ── Category selector ─────────────────────────────────────────────
            AppCard {
                Text(L.s("category"), style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Spacer(Modifier.height(12.dp))
                if (categories.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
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
                        placeholder = L.s("note"),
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
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Column {
                                Text(L.s("date"), style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Text(dateFormatted, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface))
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Action buttons ────────────────────────────────────────────────
            if (isEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PrimaryButton(
                        text = L.s("save"),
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
                        isLoading = isLoading
                    )
                    OutlineButton(
                        text = L.s("delete"),
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f),
                        color = Expense
                    )
                }
            } else {
                PrimaryButton(
                    text = L.s("save"),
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
                    isLoading = isLoading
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
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(L.s("cancel")) } }
        ) {
            DatePicker(state = dpState)
        }
    }

    // ── Delete confirm dialog ─────────────────────────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Expense, modifier = Modifier.size(32.dp)) },
            title = { Text("Xóa giao dịch?", style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface)) },
            text = { Text("Bạn không thể hoàn tác hành động này.", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    txId?.let { viewModel.delete(it) }
                }) {
                    Text("Xóa", color = Expense, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text(L.s("cancel")) } },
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
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)) {
        TypeTab(L.s("expense"), isExpense,  Expense, { onToggle(true)  }, Modifier.weight(1f))
        TypeTab(L.s("income"), !isExpense, Income,  { onToggle(false) }, Modifier.weight(1f))
    }
}

@Composable
private fun TypeTab(text: String, isSelected: Boolean, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(13.dp)).background(if (isSelected) color else Color.Transparent)
            .clickable(onClick = onClick).padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant))
    }
}

@Composable
private fun AmountInputSection(amount: String, onAmountChange: (String) -> Unit, isExpense: Boolean, currency: String, error: String) {
    val accentColor = if (isExpense) Expense else Income
    val bgColor     = if (isExpense) Expense.copy(alpha = 0.08f) else Income.copy(alpha = 0.08f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Label
            Text(
                text = "Số tiền",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            )

            // Large amount display
            Text(
                text = if (amount.isNotEmpty() && amount.toLongOrNull() != null && amount.toLong() > 0)
                    formatAmountFull(amount.toLong(), currency)
                else "0 $currency",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = accentColor,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Divider
            Divider(
                color = accentColor.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth()
            )

            // Text input - no border, just clean
            BasicTextField(
                value = formatMoneyInput(amount),
                onValueChange = { onAmountChange(onlyDigits(it)) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                ),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (amount.isEmpty()) {
                            Text(
                                text = "Nhập số tiền...",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            innerTextField()
                            if (amount.isNotEmpty()) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = currency,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }
            )

            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = Expense,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun CategoryGridItem(category: CategoryResponse, isSelected: Boolean, onClick: () -> Unit) {
    val iconStyle = categoryIconStyleForName(category.name)
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
    val catColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)

    Column(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(catColor)
            .clickable(onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AppIconBadge(
            icon = iconStyle.icon,
            size = 40.dp,
            iconSize = 22.dp,
            containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f) else iconStyle.containerColor,
            iconColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else iconStyle.iconColor
        )
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall.copy(
                color = contentColor,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

private fun categoryIconForName(name: String): ImageVector = when {
    name.contains("Ăn") -> Icons.Default.Restaurant
    name.contains("Đi lại") || name.contains("Xe") -> Icons.Default.DirectionsCar
    name.contains("Mua sắm") -> Icons.Default.ShoppingBag
    name.contains("Nhà") -> Icons.Default.Home
    name.contains("Lương") || name.contains("Thu nhập") -> Icons.Default.AttachMoney
    name.contains("Hóa đơn") || name.contains("Điện") -> Icons.Default.ReceiptLong
    name.contains("Y tế") -> Icons.Default.MedicalServices
    name.contains("Giải trí") -> Icons.Default.SportsEsports
    name.contains("Giáo dục") -> Icons.Default.School
    name.contains("Tiết kiệm") -> Icons.Default.Savings
    name.contains("Quà") -> Icons.Default.CardGiftcard
    name.contains("Đầu tư") -> Icons.Default.TrendingUp
    name.contains("Food", ignoreCase = true) ||
        name.contains("Drink", ignoreCase = true) ||
        name.contains("Dining", ignoreCase = true) -> Icons.Default.Restaurant
    name.contains("Transport", ignoreCase = true) ||
        name.contains("Travel", ignoreCase = true) -> Icons.Default.DirectionsCar
    name.contains("Shopping", ignoreCase = true) -> Icons.Default.ShoppingBag
    name.contains("Housing", ignoreCase = true) ||
        name.contains("Rent", ignoreCase = true) ||
        name.contains("Home", ignoreCase = true) -> Icons.Default.Home
    name.contains("Salary", ignoreCase = true) ||
        name.contains("Income", ignoreCase = true) -> Icons.Default.AttachMoney
    name.contains("Bill", ignoreCase = true) ||
        name.contains("Utilit", ignoreCase = true) ||
        name.contains("Electric", ignoreCase = true) -> Icons.Default.ReceiptLong
    name.contains("Health", ignoreCase = true) ||
        name.contains("Medical", ignoreCase = true) -> Icons.Default.MedicalServices
    name.contains("Entertainment", ignoreCase = true) -> Icons.Default.SportsEsports
    name.contains("Education", ignoreCase = true) -> Icons.Default.School
    name.contains("Freelance", ignoreCase = true) -> Icons.Default.Work
    name.contains("Investment", ignoreCase = true) ||
        name.contains("Invest", ignoreCase = true) -> Icons.Default.TrendingUp
    name.contains("Gift", ignoreCase = true) -> Icons.Default.CardGiftcard
    name.contains("Saving", ignoreCase = true) -> Icons.Default.Savings
    else -> Icons.Default.Category
}
