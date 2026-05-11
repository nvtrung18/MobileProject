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
import com.example.myapplication.utils.L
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
    
    // Get currency setting
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        topBar = { AppTopBar(title = L.s("savings"), onBackClick = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(L.s("goals"), style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onPrimary)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) },
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
                        SavingGoalCard(goal = goal, currency = currency, onClick = { selectedGoal = goal })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddSavingGoalDialog(
            currency = currency,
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
            currency = currency,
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
private fun SavingGoalCard(goal: SavingsGoalResponse, currency: String, onClick: () -> Unit) {
    val progress    = (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f)
    val isCompleted = goal.isCompleted

    AppCard(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (isCompleted) Income.copy(0.15f) else MaterialTheme.colorScheme.primary.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎯", fontSize = 26.sp)
                }
                Column {
                    Text(text = goal.name, style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = goal.deadline, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
            }
            if (isCompleted) {
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Income.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("✅ Hoàn thành", style = MaterialTheme.typography.labelSmall.copy(color = Income, fontWeight = FontWeight.SemiBold))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = formatAmountFull(goal.savedAmount.toLong(), currency),
                    style = MaterialTheme.typography.titleSmall.copy(color = if (isCompleted) Income else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                )
                Text(text = "/ ${formatAmountFull(goal.targetAmount.toLong(), currency)}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isCompleted) Income else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
            )
            Text(
                text = "${goal.progressPercent.toInt()}% hoàn thành",
                style = MaterialTheme.typography.labelSmall.copy(color = if (isCompleted) Income else MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSavingGoalDialog(
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var name         by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }
    var deadline     by remember { mutableStateOf(LocalDate.now().plusYears(1)) }
    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(L.s("add_tx"), style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface))

                Text(L.s("category"), style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(100.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savingPresetsData) { (emoji, label) ->
                        Column(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { name = label }.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(emoji, fontSize = 20.sp)
                            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface), maxLines = 1)
                        }
                    }
                }

                AppTextField(value = name, onValueChange = { name = it }, placeholder = "Tên mục tiêu", leadingIcon = Icons.Default.Flag)
                AppTextField(value = targetAmount, onValueChange = { targetAmount = it.filter { c -> c.isDigit() } }, placeholder = L.s("amount"), leadingIcon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Number)
                
                // Date Picker Trigger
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
                            Text(deadline.format(DateTimeFormatter.ISO_LOCAL_DATE), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface))
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (showDatePicker) {
                    val dpState = rememberDatePickerState(
                        initialSelectedDateMillis = deadline.toEpochDay() * 86_400_000L
                    )
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                dpState.selectedDateMillis?.let {
                                    deadline = LocalDate.ofEpochDay(it / 86_400_000L)
                                }
                                showDatePicker = false
                            }) { Text("Chọn") }
                        },
                        dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(L.s("cancel")) } }
                    ) {
                        DatePicker(state = dpState)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineButton(text = L.s("cancel"), onClick = onDismiss, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        text = L.s("save"),
                        onClick = {
                            val amt = targetAmount.toDoubleOrNull() ?: 0.0
                            val dl = deadline.format(DateTimeFormatter.ISO_LOCAL_DATE)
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
    currency: String,
    onDismiss: () -> Unit,
    onContribute: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var inputAmount by remember { mutableStateOf("") }
    val progress = (goal.progressPercent).toInt()

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(16.dp)) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🎯", fontSize = 32.sp)
                    Column {
                        Text(goal.name, style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface))
                        Text("${formatAmountFull(goal.savedAmount.toLong(), currency)} / ${formatAmountFull(goal.targetAmount.toLong(), currency)}", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
                LinearProgressIndicator(
                    progress = { (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                )
                Text("$progress% hoàn thành", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                Text("Nạp thêm tiền ($currency)", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                AppTextField(value = inputAmount, onValueChange = { inputAmount = it.filter { c -> c.isDigit() } }, placeholder = "Số tiền", leadingIcon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Number)

                PrimaryButton(
                    text = "➕ ${L.s("income")}",
                    onClick = {
                        val amt = inputAmount.toDoubleOrNull() ?: 0.0
                        if (amt > 0) onContribute(amt)
                    }
                )
                OutlineButton(text = "🗑 ${L.s("delete")}", onClick = onDelete, color = Expense)
            }
        }
    }
}