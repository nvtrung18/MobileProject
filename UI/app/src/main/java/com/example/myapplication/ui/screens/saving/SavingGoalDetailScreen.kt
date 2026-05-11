package com.example.myapplication.ui.screens.saving

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGoalDetailScreen(
    goalId: Long,
    onBack: () -> Unit,
    viewModel: SavingsGoalViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val goal = uiState.goals.find { it.id == goalId }
    
    val snackbarHostState = remember { SnackbarHostState() }
    var amountText by remember { mutableStateOf("") }
    
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    // Show error if any
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    if (goal == null) {
        Scaffold(topBar = { AppTopBar(title = L.s("loading"), onBackClick = onBack) }) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        return
    }

    val emoji = when {
        goal.name.contains("Học") || goal.name.contains("Edu") -> "🎓"
        goal.name.contains("Xe") || goal.name.contains("Car") -> "🚗"
        goal.name.contains("Nhà") || goal.name.contains("Home") -> "🏠"
        goal.name.contains("Lịch") || goal.name.contains("Travel") -> "✈️"
        goal.name.contains("Cưới") || goal.name.contains("Wed") -> "💍"
        else -> "🎯"
    }

    val progress = (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f)
    val daysRemaining = try {
        val deadline = LocalDate.parse(goal.deadline)
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, deadline).coerceAtLeast(0)
    } catch (e: Exception) { 0 }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (L.isVi()) "Chi tiết mục tiêu" else "Goal Details",
                onBackClick = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
            // ── Header Card ───────────────────────────────────────────────────
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primary.copy(0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 28.sp)
                    }
                    Column {
                        Text(goal.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "${formatAmountFull(goal.savedAmount.toLong(), currency)} / ${formatAmountFull(goal.targetAmount.toLong(), currency)}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                    color = if (goal.isCompleted) Income else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${goal.progressPercent.toInt()}% hoàn thành", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$daysRemaining ngày", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
            }

            // ── Update Amount Card ─────────────────────────────────────────────
            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        if (L.isVi()) "Cập nhật số tiền" else "Update Amount",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    
                    AppTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        placeholder = if (L.isVi()) "Nhập số tiền" else "Enter amount",
                        leadingIcon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Number
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                val amt = amountText.toLongOrNull() ?: 0L
                                if (amt > 0) {
                                    viewModel.contribute(goalId, amt)
                                    amountText = ""
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Income),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (L.isVi()) "Thêm tiền" else "Add",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                val amt = amountText.toLongOrNull() ?: 0L
                                if (amt > 0) {
                                    viewModel.contribute(goalId, -amt)
                                    amountText = ""
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Expense),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (L.isVi()) "Rút ra" else "Withdraw",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                    
                    Text(
                        text = "Số dư hiện tại: ${formatAmountFull(goal.savedAmount.toLong(), currency)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            // ── Delete Button ──────────────────────────────────────────────────
            OutlinedButton(
                onClick = {
                    viewModel.delete(goalId)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Expense),
                border = BorderStroke(1.dp, Expense.copy(0.3f))
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (L.isVi()) "Xóa mục tiêu" else "Delete Goal")
            }
        }
    }
}
