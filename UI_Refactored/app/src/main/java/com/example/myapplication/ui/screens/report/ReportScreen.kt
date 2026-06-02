package com.example.myapplication.ui.screens.report

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.math.pow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L

/**
 * Report screen — fixed logic:
 *  - Cancels in-flight load when period changes (via Job in ViewModel)
 *  - Trend chart shows both income & expense bars side-by-side
 *  - Week trend matches by date prefix (handles ISO datetime strings)
 *  - Month buckets have correct labels (e.g. "1-5", "6-10")
 *  - Year view uses monthly summary endpoint for totals & trend
 *  - Category section shows empty state per-period (uses the filtered breakdown)
 *  - Balance status label uses L.s() (no hardcoded strings)
 *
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

    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val periods = listOf(L.s("week"), L.s("month"), L.s("year"))

    Scaffold(
        topBar = {
            AppTopBar(
                title = L.s("reports"),
                onBackClick = onBack,
                actions = {
                    // Refresh button
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = L.s("refresh"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(
                            Icons.Default.FileDownload,
                            contentDescription = L.s("export"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Error banner ─────────────────────────────────────────────────
            if (uiState.error != null) {
                item {
                    ErrorBanner(message = uiState.error!!, onRetry = { viewModel.refresh() })
                }
            }

            // ── Period selector ───────────────────────────────────────────────
            item {
                PeriodSelector(
                    periods        = periods,
                    selectedIndex  = uiState.selectedPeriod,
                    onSelect       = viewModel::setPeriod
                )
            }

            // ── Summary cards ─────────────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard(
                        label    = L.s("income"),
                        amount   = uiState.totalIncome.toLong(),
                        color    = Income,
                        icon     = Icons.Default.TrendingUp,
                        currency = currency,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        label    = L.s("expense"),
                        amount   = uiState.totalExpense.toLong(),
                        color    = Expense,
                        icon     = Icons.Default.TrendingDown,
                        currency = currency,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Balance ───────────────────────────────────────────────────────
            item {
                BalanceCard(
                    balance  = uiState.balance,
                    currency = currency
                )
            }

            // ── Trend chart ───────────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                L.s("trend"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            // Legend
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LegendDot(color = Income,  label = L.s("income"))
                                LegendDot(color = Expense, label = L.s("expense"))
                            }
                        }

                        if (uiState.isLoading) {
                            ChartSkeleton()
                        } else if (uiState.trendPoints.isEmpty()) {
                            EmptyChart()
                        } else {
                            TrendBarChart(points = uiState.trendPoints)
                        }
                    }
                }
            }

            // ── Category breakdown ────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            L.s("category"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        when {
                            uiState.isLoading -> {
                                Box(
                                    Modifier.fillMaxWidth().height(80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color    = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            uiState.categoryBreakdown.isEmpty() -> {
                                Box(
                                    Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        L.s("no_data"),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                            else -> {
                                val breakdown   = uiState.categoryBreakdown.sortedByDescending { it.total }
                                val grandTotal  = breakdown.sumOf { it.total }.takeIf { it > 0 } ?: 1.0
                                breakdown.forEach { cat ->
                                    CategoryBreakdownRow(
                                        name       = cat.categoryName,
                                        amount     = cat.total.toLong(),
                                        percentage = (cat.total / grandTotal).toFloat(),
                                        currency   = currency
                                    )
                                    HorizontalDivider(
                                        color     = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f),
                                        thickness = 0.5.dp
                                    )
                                }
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
            onDismiss     = { showExportDialog = false },
            onExportExcel = { 
                showExportDialog = false
                viewModel.exportExcel()
            },
            onExportPDF   = { 
                showExportDialog = false
                viewModel.exportPdf()
            }
        )
    }
}

// ── Sub-components ─────────────────────────────────────────────────────────────

@Composable
private fun PeriodSelector(
    periods: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        periods.forEachIndexed { index, period ->
            val selected = selectedIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = period,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    amount: Long,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    currency: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Text(
                    text  = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color      = color,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text  = formatAmount(amount, currency),
                style = MaterialTheme.typography.titleLarge.copy(
                    color      = color,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BalanceCard(balance: Double, currency: String) {
    val positive = balance >= 0
    val color    = if (positive) Income else Expense
    val statusText = if (positive) L.s("balance_good") else L.s("balance_low")

    // Use a solid background and subtle border instead of shadow to avoid "black border" look
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        color    = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border   = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    L.s("final_balance"),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text  = formatAmountFull(balance.toLong(), currency),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color      = color,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(0.12f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text  = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color      = color,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

/** Dual-bar (income + expense) trend chart. */
@Composable
private fun TrendBarChart(points: List<TrendPoint>) {
    val barWidth   = if (points.size > 10) 8.dp else 14.dp
    val barSpacing = 2.dp

    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.Bottom
    ) {
        points.forEach { point ->
            Column(
                modifier              = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment   = Alignment.CenterHorizontally,
                verticalArrangement   = Arrangement.Bottom
            ) {
                // Income + Expense bars side-by-side
                Row(
                    modifier              = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(barSpacing),
                    verticalAlignment     = Alignment.Bottom
                ) {
                    // Use a cube-root scale (pow 1/3) for normalization so tiny values 
                    // are boosted significantly while maintaining relative order.
                    val normalizedInc = point.normalizedIncome.toDouble().pow(1.0/3.0).toFloat()
                    val incomeHeight = normalizedInc.coerceAtLeast(0.12f)
                    Box(
                        modifier = Modifier
                            .width(barWidth)
                            .fillMaxHeight(incomeHeight)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(Income.copy(alpha = 0.85f))
                    )
                    
                    val normalizedExp = point.normalizedExpense.toDouble().pow(1.0/3.0).toFloat()
                    val expenseHeight = normalizedExp.coerceAtLeast(0.12f)
                    Box(
                        modifier = Modifier
                            .width(barWidth)
                            .fillMaxHeight(expenseHeight)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(Expense.copy(alpha = 0.85f))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text  = point.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun ChartSkeleton() {
    Box(
        Modifier.fillMaxWidth().height(120.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color    = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun EmptyChart() {
    Box(
        Modifier.fillMaxWidth().height(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            L.s("no_data"),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Expense.copy(alpha = 0.1f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text     = message,
            style    = MaterialTheme.typography.bodySmall.copy(color = Expense),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = onRetry) {
            Text(L.s("retry"), color = Expense, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    name: String,
    amount: Long,
    percentage: Float,
    currency: String
) {
    val emoji = categoryEmoji(name)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically,
                modifier              = Modifier.weight(1f)
            ) {
                Text(emoji, fontSize = 18.sp)
                Text(
                    text     = L.translateCategory(name),
                    style    = MaterialTheme.typography.bodyMedium.copy(
                        color      = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text  = formatAmount(amount, currency),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color      = Expense,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text  = if (L.isVi()) "${(percentage * 100).toInt()}% tổng chi" else "${(percentage * 100).toInt()}% of total",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        LinearProgressIndicator(
            progress    = { percentage.coerceIn(0f, 1f) },
            modifier    = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color       = MaterialTheme.colorScheme.primary,
            trackColor  = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    }
}

/** Map category name to emoji — centralised for easy extension. */
private fun categoryEmoji(name: String): String = when {
    name.contains("Ăn", ignoreCase = true)        ||
    name.contains("Food", ignoreCase = true)       ||
    name.contains("Đồ ăn", ignoreCase = true)      -> "🍜"

    name.contains("Đi lại", ignoreCase = true)     ||
    name.contains("Transport", ignoreCase = true)   ||
    name.contains("Xe", ignoreCase = true)          -> "🚗"

    name.contains("Mua sắm", ignoreCase = true)    ||
    name.contains("Shopping", ignoreCase = true)    -> "🛍️"

    name.contains("Y tế", ignoreCase = true)        ||
    name.contains("Health", ignoreCase = true)      ||
    name.contains("Thuốc", ignoreCase = true)       -> "💊"

    name.contains("Giải trí", ignoreCase = true)   ||
    name.contains("Entertain", ignoreCase = true)   -> "🎮"

    name.contains("Giáo dục", ignoreCase = true)   ||
    name.contains("Education", ignoreCase = true)   -> "📚"

    name.contains("Nhà", ignoreCase = true)         ||
    name.contains("Home", ignoreCase = true)        ||
    name.contains("Tiền thuê", ignoreCase = true)   -> "🏠"

    name.contains("Lương", ignoreCase = true)       ||
    name.contains("Salary", ignoreCase = true)      ||
    name.contains("Income", ignoreCase = true)      -> "💰"

    name.contains("Điện", ignoreCase = true)        ||
    name.contains("Nước", ignoreCase = true)        ||
    name.contains("Utility", ignoreCase = true)     -> "💡"

    else -> "📌"
}

// ── Export dialog ─────────────────────────────────────────────────────────────

@Composable
private fun ExportDialog(
    onDismiss: () -> Unit,
    onExportExcel: () -> Unit,
    onExportPDF: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(L.s("export"), style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (L.isVi()) "Chọn định dạng file bạn muốn xuất:"
                    else          "Choose a format to export:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                ExportOption(
                    emoji    = "📊",
                    label    = if (L.isVi()) "Xuất file Excel (.xlsx)" else "Export Excel (.xlsx)",
                    subtitle = if (L.isVi()) "Dữ liệu dạng bảng, dễ chỉnh sửa" else "Table format, easy to edit",
                    color    = Income,
                    onClick  = onExportExcel
                )
                ExportOption(
                    emoji    = "📄",
                    label    = if (L.isVi()) "Xuất file PDF" else "Export PDF",
                    subtitle = if (L.isVi()) "Báo cáo hoàn chỉnh, dùng để in" else "Complete report, ready to print",
                    color    = Expense,
                    onClick  = onExportPDF
                )
            }
        },
        confirmButton  = {},
        dismissButton  = {
            TextButton(onClick = onDismiss) { Text(L.s("cancel")) }
        },
        shape          = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun ExportOption(
    emoji: String,
    label: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color      = color,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text  = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = color)
    }
}