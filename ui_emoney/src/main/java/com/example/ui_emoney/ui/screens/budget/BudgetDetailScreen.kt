package com.example.ui_emoney.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.AppCard
import com.example.ui_emoney.ui.components.AppIconBadge
import com.example.ui_emoney.ui.components.AppTextField
import com.example.ui_emoney.ui.components.AppTopBar
import com.example.ui_emoney.ui.components.OutlineButton
import com.example.ui_emoney.ui.components.PrimaryButton
import com.example.ui_emoney.ui.components.categoryIconStyleForName
import com.example.ui_emoney.ui.components.formatAmountFull
import com.example.ui_emoney.ui.theme.Expense
import com.example.ui_emoney.utils.L
import com.example.ui_emoney.utils.formatMoneyInput
import com.example.ui_emoney.utils.onlyDigits

@Composable
fun BudgetDetailScreen(
    budgetId: Long? = null,
    onBack: () -> Unit,
    viewModel: BudgetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val budget = uiState.budgets.find { it.id == budgetId }
    val status = budgetId?.let { uiState.statusMap[it] }
    val isEdit = budgetId != null

    var selectedCategoryId by remember(budget) { mutableStateOf(budget?.categoryId) }
    var amountText by remember(budget) { mutableStateOf(budget?.limitAmount?.toLong()?.toString() ?: "") }
    var nameText by remember(budget) { mutableStateOf(budget?.name ?: "") }
    var selectedMonth by remember(budget) { mutableStateOf((budget?.month ?: uiState.selectedMonth).toInt()) }
    var selectedYear by remember(budget) { mutableStateOf((budget?.year ?: uiState.selectedYear).toInt()) }

    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Chỉnh sửa ngân sách" else "Thêm ngân sách",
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (isEdit && budget != null && status != null) {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        val iconStyle = categoryIconStyleForName(budget.categoryName ?: budget.name ?: "")
                        AppIconBadge(
                            icon = iconStyle.icon,
                            size = 50.dp,
                            iconSize = 24.dp,
                            containerColor = iconStyle.containerColor,
                            iconColor = iconStyle.iconColor
                        )
                        Column {
                            Text(
                                budget.name ?: budget.categoryName ?: "",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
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
                        if (status.percentUsed > 100) {
                            "${status.percentUsed.toInt()}% đã dùng · vượt ${formatAmountFull((status.spentAmount - status.limitAmount).toLong(), currency)}"
                        } else {
                            "${status.percentUsed.toInt()}% đã dùng · còn ${formatAmountFull(status.remainingAmount.toLong(), currency)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (status.percentUsed > 100) Expense else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "Tên ngân sách",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    AppTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        placeholder = "Ví dụ: Ăn uống, Tiền chợ...",
                        leadingIcon = Icons.Default.Edit
                    )

                    Text(
                        "Giới hạn chi tiêu",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    AppTextField(
                        value = formatMoneyInput(amountText),
                        onValueChange = { amountText = onlyDigits(it) },
                        placeholder = "Số tiền giới hạn",
                        leadingIcon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Number
                    )

                    Text(
                        "Áp dụng cho tháng",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    MonthPicker(
                        month = selectedMonth,
                        year = selectedYear,
                        onPrevious = {
                            if (selectedMonth == 1) {
                                selectedMonth = 12
                                selectedYear -= 1
                            } else {
                                selectedMonth -= 1
                            }
                        },
                        onNext = {
                            if (selectedMonth == 12) {
                                selectedMonth = 1
                                selectedYear += 1
                            } else {
                                selectedMonth += 1
                            }
                        }
                    )
                }
            }

            if (!isEdit) {
                Text(
                    "Chọn danh mục chi tiêu",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(300.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.categories) { cat ->
                        val isSelected = selectedCategoryId == cat.id
                        val iconStyle = categoryIconStyleForName(cat.name)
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
                                    nameText = cat.name
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                AppIconBadge(
                                    icon = iconStyle.icon,
                                    size = 48.dp,
                                    iconSize = 24.dp,
                                    containerColor = iconStyle.containerColor,
                                    iconColor = iconStyle.iconColor
                                )
                                Text(cat.name, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = if (isEdit) "Lưu thay đổi" else "Tạo ngân sách",
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            if (isEdit) {
                                viewModel.update(
                                    id = budgetId!!,
                                    limitAmount = amount,
                                    categoryId = budget?.categoryId,
                                    name = nameText.ifEmpty { null },
                                    month = selectedMonth,
                                    year = selectedYear
                                )
                                onBack()
                            } else if (selectedCategoryId != null) {
                                viewModel.create(
                                    limitAmount = amount,
                                    categoryId = selectedCategoryId,
                                    name = nameText.ifEmpty { null },
                                    month = selectedMonth,
                                    year = selectedYear
                                )
                                onBack()
                            }
                        }
                    }
                )

                if (isEdit) {
                    Button(
                        onClick = {
                            viewModel.delete(budgetId!!)
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Expense),
                        border = BorderStroke(1.dp, Expense.copy(0.3f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("Xoá ngân sách")
                    }
                } else {
                    OutlineButton(text = if (L.isVi()) "Huỷ" else "Cancel", onClick = onBack)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MonthPicker(
    month: Int,
    year: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.ChevronLeft, contentDescription = null)
        }
        Text(
            "Tháng $month/$year",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}
