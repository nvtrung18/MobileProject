package com.example.myapplication.ui.screens.report

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.CategoryExpenseResponse
import com.example.myapplication.data.network.model.MonthlySummaryResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L

/**
 * API: GET /api/Transactions/GetAll | GET /api/Reports/exportexcel | GET /api/Reports/export-pdf
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit = {},
    viewModel: ReportViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showExportDialog by remember { mutableStateOf(false) }

    val p1 = L.s("week")
    val p2 = L.s("month")
    val p3 = L.s("year")
    val periods = listOf(p1, p2, p3)
    
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val totalIncome  = uiState.totalIncome
    val totalExpense = uiState.totalExpense
    val balance      = totalIncome - totalExpense
    val breakdown    = uiState.categoryBreakdown
    val totalBreakdown = breakdown.sumOf { it.total }.takeIf { it > 0 } ?: 1.0

    Scaffold(
        topBar = {
            AppTopBar(
                title = L.s("reports"),
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(Icons.Default.FileDownload, contentDescription = L.s("export"), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Period selector ───────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    periods.forEachIndexed { index, period ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (uiState.selectedPeriod == index) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { viewModel.setPeriod(index) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (uiState.selectedPeriod == index) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // ── Summary cards ─────────────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryReportCard(L.s("income"), totalIncome.toLong(), Income, "📈", currency, modifier = Modifier.weight(1f))
                    SummaryReportCard(L.s("expense"), totalExpense.toLong(), Expense, "📉", currency, modifier = Modifier.weight(1f))
                }
            }

            // Balance
            item {
                AppCard(backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(L.s("final_balance"), style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(
                                text = formatAmountFull(balance.toLong(), currency),
                                style = MaterialTheme.typography.headlineMedium.copy(color = if (balance >= 0) Income else Expense, fontWeight = FontWeight.Bold)
                            )
                        }
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(if (balance >= 0) Income.copy(0.1f) else Expense.copy(0.1f)).padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (balance >= 0) (if (L.isVi()) "✅ Tốt" else "✅ Good") else (if (L.isVi()) "⚠️ Thấp" else "⚠️ Low"),
                                style = MaterialTheme.typography.labelSmall.copy(color = if (balance >= 0) Income else Expense, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // ── Chart ─────────────────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(L.s("trend"), style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface))
                        
                        TrendBarChart(uiState.trendData, uiState.trendLabels)
                    }
                }
            }

            // ── Category breakdown ────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(L.s("category"), style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface))
                        if (uiState.isLoading) {
                            Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            }
                        } else if (breakdown.isEmpty()) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                                Text(L.s("no_data"), style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            }
                        } else {
                            breakdown.sortedByDescending { it.total }.forEach { cat ->
                                CategoryBreakdownRow(
                                    name       = cat.categoryName,
                                    amount     = cat.total.toLong(),
                                    percentage = (cat.total / totalBreakdown).toFloat(),
                                    currency   = currency
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExportExcel = { showExportDialog = false },
            onExportPDF = { showExportDialog = false }
        )
    }
}

@Composable
private fun SummaryReportCard(label: String, amount: Long, color: Color, emoji: String, currency: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 16.sp)
                Text(text = label, style = MaterialTheme.typography.labelMedium.copy(color = color, fontWeight = FontWeight.Bold))
            }
            Text(
                text = formatAmount(amount, currency),
                style = MaterialTheme.typography.titleLarge.copy(color = color, fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun TrendBarChart(data: List<Float>, labels: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth().height(160.dp).padding(top = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { index, label ->
            val value = data.getOrNull(index) ?: 0.05f
            
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .width(if (labels.size > 15) 6.dp else 16.dp)
                        .fillMaxHeight(value.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(0.4f))
                            )
                        )
                )
                Spacer(Modifier.height(8.dp))
                Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(name: String, amount: Long, percentage: Float, currency: String) {
    val emoji = when {
        name.contains("Ăn") || name.contains("Food") -> "🍜"
        name.contains("Đi lại") || name.contains("Transport") -> "🚗"
        name.contains("Mua sắm") || name.contains("Shopping") -> "🛍️"
        name.contains("Y tế") || name.contains("Health") -> "💊"
        name.contains("Giải trí") || name.contains("Entertain") -> "🎮"
        name.contains("Giáo dục") || name.contains("Education") -> "📚"
        name.contains("Nhà") || name.contains("Home") -> "🏠"
        else -> "📌"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 18.sp)
                Text(text = name, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "${(percentage * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                Text(text = formatAmount(amount, currency), style = MaterialTheme.typography.titleSmall.copy(color = Expense, fontWeight = FontWeight.Bold))
            }
        }
        LinearProgressIndicator(
            progress = { percentage.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    }
}

@Composable
private fun ExportDialog(
    onDismiss: () -> Unit,
    onExportExcel: () -> Unit,
    onExportPDF: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(L.s("export"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (L.isVi()) "Chọn định dạng file bạn muốn xuất:" else "Choose a format to export:",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                ExportOption(
                    emoji = "📊",
                    label = if (L.isVi()) "Xuất file Excel (.xlsx)" else "Export Excel (.xlsx)",
                    subtitle = if (L.isVi()) "Dữ liệu dạng bảng, dễ chỉnh sửa" else "Table format, easy to edit",
                    color = Income,
                    onClick = onExportExcel
                )
                ExportOption(
                    emoji = "📄",
                    label = if (L.isVi()) "Xuất file PDF" else "Export PDF",
                    subtitle = if (L.isVi()) "Báo cáo hoàn chỉnh, dùng để in" else "Complete report, ready to print",
                    color = Expense,
                    onClick = onExportPDF
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(L.s("cancel")) }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun ExportOption(emoji: String, label: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = 0.08f)).clickable(onClick = onClick).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Column {
            Text(text = label, style = MaterialTheme.typography.titleSmall.copy(color = color, fontWeight = FontWeight.Bold))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = color)
    }
}

