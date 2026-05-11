package com.example.myapplication.ui.screens.saving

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.AppTextField
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.EmptyState
import com.example.myapplication.ui.components.OutlineButton
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.formatCurrency
import com.example.myapplication.ui.components.formatCurrencyFull
import com.example.myapplication.ui.components.savingPresets
import com.example.myapplication.ui.components.tr
import com.example.myapplication.ui.theme.Expense
import com.example.myapplication.ui.theme.ExpenseLight
import com.example.myapplication.ui.theme.Income
import com.example.myapplication.ui.theme.IncomeLight
import com.example.myapplication.ui.theme.Primary

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/saving/SavingGoalScreen.kt
 *
 * Màn hình quản lý mục tiêu tiết kiệm.
 * API: GET /api/SavingGoal/GetAllSavingGoals | POST /api/SavingGoal/Create
 *      PUT /api/SavingGoal/UpdateAmount | DELETE /api/SavingGoal/DeleteSaving
 */

data class SavingGoalItem(
    val id: String,
    val title: String,
    val emoji: String,
    val targetAmount: Long,
    val currentAmount: Long,
    val deadline: String?
)

val mockSavingGoals = listOf(
    SavingGoalItem("1", "Học khóa lập trình", "🎓", 8_000_000, 3_200_000, "30/12/2025"),
    SavingGoalItem("2", "Mua xe máy", "🚗", 30_000_000, 5_000_000, "01/06/2026")
)

@Composable
fun SavingGoalScreen(
    onBack: () -> Unit = {},
    viewModel: SavingGoalViewModel = viewModel()
) {
    val goals by viewModel.goals.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoal by remember { mutableStateOf<SavingGoalItem?>(null) }

    Scaffold(
        topBar = { AppTopBar(title = "Mục tiêu tiết kiệm".tr, onBackClick = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Tạo mục tiêu".tr, style = MaterialTheme.typography.labelLarge.copy(color = Color.White)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                onClick = { showAddDialog = true },
                containerColor = Primary
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (goals.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "🎯",
                        title = "Chưa có mục tiêu".tr,
                        subtitle = "Tạo mục tiêu tiết kiệm đầu tiên của bạn".tr
                    )
                }
            } else {
                items(goals) { goal ->
                    SavingGoalCard(
                        goal = goal,
                        onClick = { selectedGoal = goal }
                    )
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddSavingGoalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, emoji, target, deadline ->
                viewModel.addGoal(title, emoji, target, deadline)
                showAddDialog = false
            }
        )
    }

    selectedGoal?.let { goal ->
        EditSavingGoalDialog(
            goal = goal,
            onDismiss = { selectedGoal = null },
            onUpdate = { goalId, delta, isAdd ->
                viewModel.updateAmount(goalId, delta, isAdd)
                selectedGoal = null
            },
            onDelete = { goalId ->
                viewModel.deleteGoal(goalId)
                selectedGoal = null
            }
        )
    }
}

@Composable
private fun SavingGoalCard(goal: SavingGoalItem, onClick: () -> Unit) {
    val progress = (goal.currentAmount.toFloat() / goal.targetAmount).coerceIn(0f, 1f)
    val isCompleted = progress >= 1f

    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isCompleted) Income.copy(0.15f) else Primary.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = goal.emoji, fontSize = 26.sp)
                }
                Column {
                    Text(text = goal.title, style = MaterialTheme.typography.titleMedium)
                    if (goal.deadline != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = goal.deadline,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IncomeLight)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✅ Hoàn thành".tr,
                        style = MaterialTheme.typography.labelSmall.copy(color = Income, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Progress
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatCurrencyFull(goal.currentAmount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isCompleted) Income else Primary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "/ ${formatCurrencyFull(goal.targetAmount)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isCompleted) Income else Primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                text = "${(progress * 100).toInt()}% hoàn thành",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isCompleted) Income else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun AddSavingGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎯") }
    var targetAmount by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }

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
                Text("Thêm mục tiêu tiết kiệm".tr, style = MaterialTheme.typography.headlineSmall)

                // Presets
                Text("Mục tiêu phổ biến".tr, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(100.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savingPresets) { preset ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selectedEmoji == preset.emoji) Primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    selectedEmoji = preset.emoji
                                    title = preset.name
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = preset.emoji, fontSize = 20.sp)
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selectedEmoji == preset.emoji) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                AppTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "Nhập mục tiêu của bạn...".tr,
                    leadingIcon = Icons.Default.Flag
                )

                AppTextField(
                    value = targetAmount,
                    onValueChange = { targetAmount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền mục tiêu".tr,
                    leadingIcon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )

                AppTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    placeholder = "Chọn ngày hoàn thành (dd/MM/yyyy, tuỳ chọn)".tr,
                    leadingIcon = Icons.Default.CalendarMonth
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton(text = "Huỷ".tr, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Tạo mục tiêu".tr,
                        onClick = {
                            val amt = targetAmount.toLongOrNull() ?: 0L
                            if (title.isNotEmpty() && amt > 0) {
                                onConfirm(title, selectedEmoji, amt, deadline.ifEmpty { null })
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditSavingGoalDialog(
    goal: SavingGoalItem,
    onDismiss: () -> Unit,
    onUpdate: (String, Long, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var inputAmount by remember { mutableStateOf("") }
    val remaining = goal.targetAmount - goal.currentAmount
    val progress = (goal.currentAmount.toFloat() / goal.targetAmount * 100).toInt()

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
                // Header
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = goal.emoji, fontSize = 32.sp)
                    Column {
                        Text(text = goal.title, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${formatCurrencyFull(goal.currentAmount)} / ${formatCurrencyFull(goal.targetAmount)}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }

                // Progress
                LinearProgressIndicator(
                    progress = { goal.currentAmount.toFloat() / goal.targetAmount },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = Primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("$progress% hoàn thành", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Text("Còn lại: ${formatCurrency(remaining)}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    if (goal.deadline != null)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${goal.deadline} (0 ngày)", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                }

                // Amount input
                Text("Cập nhật số tiền".tr, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                AppTextField(
                    value = inputAmount,
                    onValueChange = { inputAmount = it.filter { c -> c.isDigit() } },
                    placeholder = "Số tiền".tr,
                    leadingIcon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )
                Text(
                    text = "Số dư hiện tại: ${formatCurrencyFull(goal.currentAmount)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )

                // Add/Withdraw buttons
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val amt = inputAmount.toLongOrNull() ?: 0L
                            if (amt > 0) onUpdate(goal.id, amt, true)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text("Thêm tiền".tr, style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                    }
                    Button(
                        onClick = {
                            val amt = inputAmount.toLongOrNull() ?: 0L
                            if (amt > 0) onUpdate(goal.id, amt, false)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ExpenseLight),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp), tint = Expense)
                        Spacer(Modifier.width(4.dp))
                        Text("Rút ra".tr, style = MaterialTheme.typography.labelLarge.copy(color = Expense))
                    }
                }

                OutlineButton(
                    text = "🗑 Xóa mục tiêu".tr,
                    onClick = { onDelete(goal.id) },
                    color = Expense
                )
            }
        }
    }
}