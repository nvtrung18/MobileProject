package com.example.ui_emoney.ui.screens.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.ui_emoney.ui.components.BudgetProgressBar
import com.example.ui_emoney.ui.components.CategoryIconGrid
import com.example.ui_emoney.ui.components.OutlineButton
import com.example.ui_emoney.ui.components.PrimaryButton
import com.example.ui_emoney.ui.components.budgetProgressColor
import com.example.ui_emoney.ui.components.categoryIconStyleForName
import com.example.ui_emoney.ui.components.formatAmountFull
import com.example.ui_emoney.ui.theme.Expense
import com.example.ui_emoney.utils.CategoryIconResolver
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
    val tokenStore = remember { com.example.ui_emoney.data.AppDependencies.getTokenStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")
    val budgetThreshold by tokenStore.budgetThreshold.collectAsState(initial = 80)

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) L.s("budget_edit_title") else L.s("budget_add_title"),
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
                        val iconStyle = uiState.categories
                            .find { it.id == budget.categoryId }
                            ?.let { CategoryIconResolver.resolveCategoryStyle(it) }
                            ?: categoryIconStyleForName(budget.categoryName ?: budget.name ?: "")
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
                    BudgetProgressBar(
                        percentUsed = status.percentUsed.toFloat(),
                        spent = status.spentAmount.toLong(),
                        limit = budget.limitAmount.toLong()
                    )
                    Spacer(Modifier.height(8.dp))
                    val statusColor = budgetProgressColor(
                        percentUsed = status.percentUsed.toFloat(),
                        threshold = budgetThreshold
                    )
                    Text(
                        if (status.percentUsed > 100) {
                            "${status.percentUsed.toInt()}% đã dùng · vượt ${formatAmountFull((status.spentAmount - status.limitAmount).toLong(), currency)}"
                        } else {
                            "${status.percentUsed.toInt()}% đã dùng · còn ${formatAmountFull(status.remainingAmount.toLong(), currency)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = if (status.percentUsed >= budgetThreshold) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                }
            }

            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        L.s("budget_name"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    AppTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        placeholder = L.s("budget_name_hint"),
                        leadingIcon = Icons.Default.Edit
                    )

                    Text(
                        L.s("budget_limit_label"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    AppTextField(
                        value = formatMoneyInput(amountText),
                        onValueChange = { amountText = onlyDigits(it) },
                        placeholder = L.s("budget_limit_hint"),
                        leadingIcon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Number
                    )

                    Text(
                        L.s("budget_month_for"),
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
                    L.s("budget_category"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                CategoryIconGrid(
                    categories = uiState.categories,
                    selectedId = selectedCategoryId,
                    onSelect = { id ->
                        selectedCategoryId = id
                        nameText = uiState.categories.find { it.id == id }?.name ?: nameText
                    },
                    filterType = "EXPENSE"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = if (isEdit) L.s("save_changes") else L.s("budget_create_btn"),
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
                        Text(L.s("budget_delete"))
                    }
                } else {
                    OutlineButton(text = L.s("cancel"), onClick = onBack)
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
            "${L.s("budget_period")} $month/$year",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}
