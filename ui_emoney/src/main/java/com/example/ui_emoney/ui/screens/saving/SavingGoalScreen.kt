package com.example.ui_emoney.ui.screens.saving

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.data.network.model.SavingsGoalResponse
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import com.example.ui_emoney.utils.formatMoneyInput
import com.example.ui_emoney.utils.onlyDigits
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SavingPreset(
    val label: String,
    val icon: ImageVector,
    val iconColor: Color,
    val iconBg: Color
)

val savingPresets = listOf(
    SavingPreset("preset_education", Icons.Default.School, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("preset_vehicle", Icons.Default.DirectionsCar, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("preset_home", Icons.Default.Home, Color(0xFF00B894), Color(0xFFE0F5F0)),
    SavingPreset("preset_travel", Icons.Default.Flight, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("preset_tech", Icons.Default.Laptop, Color(0xFF6C5CE7), Color(0xFFEDE9FF)),
    SavingPreset("preset_wedding", Icons.Default.Favorite, Color(0xFFE17055), Color(0xFFFDF0ED))
)

private val SavingFieldBg = Color(0xFFEDEBF6)
private val SavingFieldIconColor = Color(0xFF6F7485)
private val SavingFieldIconBg = Color(0xFFE7E4F0)

@Composable
private fun SavingDialogIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
) {
    AppIconBadge(
        icon = imageVector,
        modifier = modifier,
        size = 40.dp,
        iconSize = 20.dp,
        containerColor = if (isSelected) iconColor else containerColor,
        iconColor = if (isSelected) Color.White else iconColor
    )
}

@Composable
fun TargetIcon(modifier: Modifier = Modifier) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF8F94FB), Color(0xFF00CEC9)))
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.TrackChanges,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun SavingGradientProgressBar(percentage: Float) {
    val progressBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8F94FB), Color(0xFF00CEC9))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFFEDEBF6))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(percentage.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(5.dp))
                .background(progressBrush)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGoalScreen(
    onBack: () -> Unit = {},
    onNavigateToDetail: (Long) -> Unit = {},
    viewModel: SavingsGoalViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog   by remember { mutableStateOf(false) }
    
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SavingHeader(
                    onBack = onBack,
                    onAdd = { showAddDialog = true },
                    topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                if (uiState.goals.isEmpty()) {
                    item {
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            EmptyState(
                                icon = Icons.Default.TrackChanges,
                                title = L.s("no_goals"),
                                subtitle = L.s("create_first_goal")
                            )
                        }
                    }
                } else {
                    items(uiState.goals, key = { it.id }) { goal ->
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            SavingGoalCard(
                                goal = goal,
                                currency = currency,
                                onClick = { onNavigateToDetail(goal.id) }
                            )
                        }
                    }
                }

                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, Color(0xFF8F94FB)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8F94FB))
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text(L.s("add_goal"), style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold))
                            }
                        }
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
}

@Composable
private fun SavingHeader(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    topPadding: Dp
) {
    val headerGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(headerGradient)
            .padding(horizontal = 8.dp)
            .padding(top = topPadding + 16.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(start = 10.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Text(
            text = L.s("savings"),
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
        IconButton(
            onClick = onAdd,
            modifier = Modifier
                .padding(end = 10.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = Color.White
            )
        }
    }
}


@Composable
private fun SavingGoalCard(goal: SavingsGoalResponse, currency: String, onClick: () -> Unit) {
    val progress    = (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f)
    val isCompleted = goal.isCompleted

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
                // Concentric circles target icon
                TargetIcon()
                Column {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = L.s("deadline_label") + ": ${goal.deadline}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
            if (isCompleted) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Income.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Income,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        L.s("completed"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Income,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = formatAmountFull(goal.savedAmount.toLong(), currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF8F94FB),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = " / ${formatAmountFull(goal.targetAmount.toLong(), currency)}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            SavingGradientProgressBar(percentage = progress)
            Text(
                text = "${goal.progressPercent.toInt()}% " + L.s("completed_percent"),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isCompleted) Income else MaterialTheme.colorScheme.onSurfaceVariant
                )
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
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = L.s("add_saving_goal"),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )

                Text(
                    text = L.s("category").uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savingPresets) { preset ->
                        val localizedLabel = L.s(preset.label)
                        val isSelected = name == localizedLabel
                        val cardBg = if (isSelected) preset.iconBg else Color(0xFFF3F2FA)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBg)
                                .clickable { name = localizedLabel }
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) preset.iconColor else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SavingDialogIcon(
                                imageVector = preset.icon,
                                isSelected = isSelected,
                                iconColor = preset.iconColor,
                                containerColor = preset.iconBg
                            )
                            Text(
                                text = localizedLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) preset.iconColor else Color(0xFF2D2B55),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                // Field: Tên mục tiêu (with concentric circles leading icon)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = {
                        Text(
                            L.s("goal_name"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        SavingDialogIcon(
                            imageVector = Icons.Default.TrackChanges,
                            modifier = Modifier.padding(start = 8.dp),
                            iconColor = SavingFieldIconColor,
                            containerColor = SavingFieldIconBg
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = SavingFieldBg,
                        unfocusedContainerColor = SavingFieldBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Field: Số tiền mục tiêu
                OutlinedTextField(
                    value = formatMoneyInput(targetAmount),
                    onValueChange = { targetAmount = onlyDigits(it) },
                    placeholder = {
                        Text(
                            L.s("target_amount"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        SavingDialogIcon(
                            imageVector = Icons.Default.AttachMoney,
                            modifier = Modifier.padding(start = 8.dp),
                            iconColor = SavingFieldIconColor,
                            containerColor = SavingFieldIconBg
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = SavingFieldBg,
                        unfocusedContainerColor = SavingFieldBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Field: Ngày hạn picker trigger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SavingFieldBg)
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SavingDialogIcon(
                        imageVector = Icons.Default.CalendarMonth,
                        modifier = Modifier.padding(start = 8.dp),
                        iconColor = SavingFieldIconColor,
                        containerColor = SavingFieldIconBg
                    )
                    Text(
                        text = L.s("deadline") + ": ${deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    )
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
                            }) { Text(L.s("choose")) }
                        },
                        dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(L.s("cancel")) } }
                    ) {
                        DatePicker(state = dpState)
                    }
                }

                // Dialog Buttons (Hủy - Outlined Purple, Lưu - Gradient Purple-Cyan)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF8F94FB)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8F94FB))
                    ) {
                        Text(L.s("cancel"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    val saveGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(saveGradient)
                            .clickable {
                                val amt = targetAmount.toDoubleOrNull() ?: 0.0
                                val dl = deadline.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                if (name.isNotEmpty() && amt > 0) onConfirm(name, amt, dl)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = L.s("save"),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
