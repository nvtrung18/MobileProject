package com.example.ui_emoney.ui.screens.saving

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import com.example.ui_emoney.utils.formatMoneyInput
import com.example.ui_emoney.utils.onlyDigits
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
    
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    // Show error if any
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    if (goal == null) {
        Scaffold(
            topBar = { AppTopBar(title = L.s("loading"), onBackClick = onBack) }
        ) { p ->
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        return
    }

    val progress = (goal.progressPercent / 100).toFloat().coerceIn(0f, 1f)
    val daysRemaining = try {
        val deadline = LocalDate.parse(goal.deadline)
        val today = LocalDate.now()
        ChronoUnit.DAYS.between(today, deadline).coerceAtLeast(0)
    } catch (e: Exception) { 0 }

    Scaffold(
        topBar = {
            val headerGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
            Box(modifier = Modifier.fillMaxWidth().background(headerGradient)) {
                TopAppBar(
                    title = {
                        Text(
                            L.s("goal_detail"),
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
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
            // ── Goal Info Header Card ────────────────────────────────────────
            AppCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TargetIcon()
                    Column {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = goal.deadline,
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Text(
                            text = "$daysRemaining " + L.s("days_remaining"),
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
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
                Spacer(Modifier.height(8.dp))
                SavingGradientProgressBar(percentage = progress)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${goal.progressPercent.toInt()}% " + L.s("completed_percent"),
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            // ── Update Amount Card ───────────────────────────────────────────
            AppCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = L.s("update_amount"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    
                    // Pill-shaped input field with light gray background
                    OutlinedTextField(
                        value = formatMoneyInput(amountText),
                        onValueChange = { amountText = onlyDigits(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                L.s("enter_amount"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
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
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color(0xFFEDEBF6),
                            unfocusedContainerColor = Color(0xFFEDEBF6),
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Text(
                        text = L.s("current_saved_balance") + ": " + formatAmountFull(goal.savedAmount.toLong(), currency) + " đ",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gradient Add Money Button
                        val gradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(gradient)
                                .clickable {
                                    val amt = amountText.toLongOrNull() ?: 0L
                                    if (amt > 0) {
                                        viewModel.contribute(goalId, amt)
                                        amountText = ""
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(L.s("add_money"), style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                            }
                        }

                        // Outline Withdraw Money Button (Red Border)
                        OutlinedButton(
                            onClick = {
                                val amt = amountText.toLongOrNull() ?: 0L
                                if (amt > 0) {
                                    viewModel.contribute(goalId, -amt)
                                    amountText = ""
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFE17055)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE17055))
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = null, tint = Color(0xFFE17055), modifier = Modifier.size(16.dp))
                                Text(L.s("withdraw"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            // ── Delete Goal Button (Full Width Red Border) ───────────────────
            OutlinedButton(
                onClick = {
                    viewModel.delete(goalId)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE17055)),
                border = BorderStroke(1.5.dp, Color(0xFFE17055))
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFE17055))
                Spacer(Modifier.width(8.dp))
                Text(L.s("delete_goal"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
