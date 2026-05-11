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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.SavingsGoalResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val savingPresetsData = listOf(
    "🎓" to "Học tập", "🚗" to "Xe cộ", "🏠" to "Nhà ở",
    "✈️" to "Du lịch", "💻" to "Công nghệ", "💒" to "Kết hôn"
)

@Composable
fun SavingGoalScreen(
    onBack: () -> Unit = {},
    viewModel: SavingsGoalViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog   by remember { mutableStateOf(false) }
    var selectedGoal    by remember { mutableStateOf<SavingsGoalResponse?>(null) }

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
                if (uiState.goals.isEmpty()) {
                    item {
                        EmptyState(emoji = "🎯", title = "Chưa có mục tiêu", subtitle = "Tạo mục tiêu tiết kiệm đầu tiên")
                    }
                } else {
                    items(uiState.goals, key = { it.id }) { goal ->
                        SavingGoalCard(goal = goal, onClick = { selectedGoal = goal })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddSavingGoalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, target, deadline ->
                viewModel.create(name, target, deadline)
                showAddDialog = false
            }
        )
    }

    selectedGoal?.let { goal ->
        EditSavingGoalDialog(
            goal = goal,
            onDismiss = { selectedGoal = null },
            onContribute = { amount ->
                viewModel.contribute(goal.id, amount)
                selectedGoal = null
            },
            onDelete = {
                viewModel.delete(goal.id)
                selectedGoal = null
            }
        )
    }
}

@Composable
private fun SavingGoalCard(goal: SavingsGoalResponse, onClick: () -> Unit) {
    val progress    = (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f)
    val isCompleted = goal.isCompleted

    AppCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (isCompleted) Income.copy(0.15f) else Primary.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎯", fontSize = 26.sp)
                }
                Column {
                    Text(text = goal.name, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                        Text(text = goal.deadline, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (isCompleted) {
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(IncomeLight).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("✅ Hoàn thành", style = MaterialTheme.typography.labelSmall.copy(color = Income, fontWeight = FontWeight.SemiBold))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = formatVNDFull(goal.savedAmount.toLong()),
                    style = MaterialTheme.typography.titleSmall.copy(color = if (isCompleted) Income else Primary, fontWeight = FontWeight.Bold)
                )
                Text(text = "/ ${formatVNDFull(goal.targetAmount.toLong())}", style = MaterialTheme.typography.bodySmall)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isCompleted) Income else Primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                text = "${goal.progressPercent.toInt()}% hoàn thành",
                style = MaterialTheme.typography.labelSmall.copy(color = if (isCompleted) Income else TextSecondary)
            )
        }
    }
}

@Composable
private fun AddSavingGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var name         by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }
    var deadline     by remember { mutableStateOf("") }  // yyyy-MM-dd

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Thêm mục tiêu tiết kiệm", style = MaterialTheme.typography.headlineSmall)

                Text("Gợi ý phổ biến", style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(100.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savingPresetsData) { (emoji, label) ->
                        Column(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(SurfaceVariant)
                                .clickable { name = label }.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(emoji, fontSize = 20.sp)
                            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                AppTextField(value = name, onValueChange = { name = it }, placeholder = "Tên mục tiêu", leadingIcon = Icons.Default.Flag)
                AppTextField(value = targetAmount, onValueChange = { targetAmount = it.filter { c -> c.isDigit() } }, placeholder = "Số tiền mục tiêu (VND)", leadingIcon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Number)
                AppTextField(value = deadline, onValueChange = { deadline = it }, placeholder = "Ngày hoàn thành (yyyy-MM-dd)", leadingIcon = Icons.Default.CalendarMonth)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton(text = "Huỷ".tr, onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = "Tạo mục tiêu".tr,
                        onClick = {
                            val amt = targetAmount.toDoubleOrNull() ?: 0.0
                            val dl = deadline.ifBlank {
                                LocalDate.now().plusYears(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
                            }
                            if (name.isNotEmpty() && amt > 0) onConfirm(name, amt, dl)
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
    goal: SavingsGoalResponse,
    onDismiss: () -> Unit,
    onContribute: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var inputAmount by remember { mutableStateOf("") }
    val progress = (goal.progressPercent).toInt()

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🎯", fontSize = 32.sp)
                    Column {
                        Text(goal.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${formatVNDFull(goal.savedAmount.toLong())} / ${formatVNDFull(goal.targetAmount.toLong())}", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    }
                }
                LinearProgressIndicator(
                    progress = { (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = Primary, trackColor = BorderLight
                )
                Text("$progress% hoàn thành", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))

                Text("Nạp thêm tiền (VND)", style = MaterialTheme.typography.titleSmall.copy(color = TextSecondary))
                AppTextField(value = inputAmount, onValueChange = { inputAmount = it.filter { c -> c.isDigit() } }, placeholder = "Số tiền", leadingIcon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Number)

                PrimaryButton(
                    text = "➕ Nạp tiền",
                    onClick = {
                        val amt = inputAmount.toDoubleOrNull() ?: 0.0
                        if (amt > 0) onContribute(amt)
                    }
                )
                OutlineButton(text = "🗑 Xóa mục tiêu", onClick = onDelete, color = Expense)
            }
        }
    }
}