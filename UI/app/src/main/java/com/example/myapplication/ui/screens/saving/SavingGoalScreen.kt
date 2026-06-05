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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.myapplication.utils.formatMoneyInput
import com.example.myapplication.utils.onlyDigits
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SavingPreset(
    val label: String,
    val icon: ImageVector,
    val iconColor: Color,
    val iconBg: Color
)

val savingPresets = listOf(
    SavingPreset("Học tập", Icons.Default.School, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("Xe cộ", Icons.Default.DirectionsCar, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("Nhà ở", Icons.Default.Home, Color(0xFF00B894), Color(0xFFE0F5F0)),
    SavingPreset("Du lịch", Icons.Default.Flight, Color(0xFF5390F5), Color(0xFFE8F0FE)),
    SavingPreset("Công nghệ", Icons.Default.Laptop, Color(0xFF6C5CE7), Color(0xFFEDE9FF)),
    SavingPreset("Kết hôn", Icons.Default.Favorite, Color(0xFFE17055), Color(0xFFFDF0ED))
)

@Composable
fun TargetIcon(modifier: Modifier = Modifier) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF8F94FB), Color(0xFF00CEC9)))
    Canvas(
        modifier = modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
    ) {
        val maxRadius = size.minDimension / 2
        val strokeW = 2.dp.toPx()
        
        // Concentric circles
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = maxRadius * 0.72f,
            style = Stroke(width = strokeW)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = maxRadius * 0.46f,
            style = Stroke(width = strokeW)
        )
        drawCircle(
            color = Color.White,
            radius = maxRadius * 0.2f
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
    
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        topBar = {
            val headerGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
            Box(modifier = Modifier.fillMaxWidth().background(headerGradient)) {
                TopAppBar(
                    title = {
                        Text(
                            "Tiết kiệm",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.goals.isEmpty()) {
                    item {
                        EmptyState(emoji = "🎯", title = "Chưa có mục tiêu", subtitle = "Tạo mục tiêu tiết kiệm đầu tiên")
                    }
                } else {
                    items(uiState.goals, key = { it.id }) { goal ->
                        SavingGoalCard(
                            goal = goal,
                            currency = currency,
                            onClick = { onNavigateToDetail(goal.id) }
                        )
                    }
                }
                
                // Dashboard-aligned dotted border 'Thêm mục tiêu' button
                item {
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
                            Text("Thêm mục tiêu", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold))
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
                            text = "Hạn: ${goal.deadline}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Income.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "✅ Hoàn thành",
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
                    text = formatAmountFull(goal.savedAmount.toLong(), currency) + " đ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFF8F94FB),
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = " / ${formatAmountFull(goal.targetAmount.toLong(), currency)} đ",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
            SavingGradientProgressBar(percentage = progress)
            Text(
                text = "${goal.progressPercent.toInt()}% hoàn thành",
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
                    text = "Thêm mục tiêu tiết kiệm",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )

                Text(
                    text = "DANH MỤC",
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
                        val isSelected = name == preset.label
                        val cardBg = if (isSelected) Color(0xFFEDE9FF) else Color(0xFFF3F2FA)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBg)
                                .clickable { name = preset.label }
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) Color(0xFF8F94FB) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(preset.iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = preset.icon,
                                    contentDescription = null,
                                    tint = preset.iconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF2D2B55),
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
                            "Tên mục tiêu",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            val maxRadius = size.minDimension / 2
                            val strokeW = 1.5.dp.toPx()
                            drawCircle(color = Color(0xFF8C8AAA), radius = maxRadius, style = Stroke(width = strokeW))
                            drawCircle(color = Color(0xFF8C8AAA), radius = maxRadius * 0.6f, style = Stroke(width = strokeW))
                            drawCircle(color = Color(0xFF8C8AAA), radius = maxRadius * 0.25f)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color(0xFFEDEBF6),
                        unfocusedContainerColor = Color(0xFFEDEBF6)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Field: Số tiền mục tiêu
                OutlinedTextField(
                    value = formatMoneyInput(targetAmount),
                    onValueChange = { targetAmount = onlyDigits(it) },
                    placeholder = {
                        Text(
                            "Số tiền mục tiêu",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = "đ",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color(0xFFEDEBF6),
                        unfocusedContainerColor = Color(0xFFEDEBF6)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Field: Ngày hạn picker trigger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFEDEBF6))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Ngày hạn: ${deadline.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))}",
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
                            }) { Text("Chọn") }
                        },
                        dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Hủy") } }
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
                        Text("Hủy", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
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
                            text = "Lưu",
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
