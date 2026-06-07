package com.example.ui_emoney.ui.screens.report

import android.graphics.Paint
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L

enum class ChartType { BAR, LINE }

fun categoryIconForName(name: String?): ImageVector = when {
    name == null -> Icons.Default.Payment
    name.contains("Ăn") || name.contains("Food") -> Icons.Default.Restaurant
    name.contains("Đi lại") || name.contains("Transport") || name.contains("Xe") -> Icons.Default.DirectionsCar
    name.contains("Mua sắm") || name.contains("Shopping") -> Icons.Default.ShoppingBag
    name.contains("Lương") || name.contains("Salary") || name.contains("Thu nhập") -> Icons.Default.AttachMoney
    name.contains("Hóa đơn") || name.contains("Bill") || name.contains("Điện") -> Icons.Default.ReceiptLong
    name.contains("Y tế") || name.contains("Health") || name.contains("Medical") -> Icons.Default.MedicalServices
    name.contains("Giải trí") || name.contains("Game") || name.contains("Entertain") -> Icons.Default.SportsEsports
    name.contains("Giáo dục") || name.contains("Education") || name.contains("Học") -> Icons.Default.School
    name.contains("Du lịch") || name.contains("Travel") || name.contains("Lịch") -> Icons.Default.Flight
    name.contains("Cưới") || name.contains("Wed") || name.contains("Hôn") -> Icons.Default.CardGiftcard
    else -> Icons.Default.Category
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit = {},
    viewModel: ReportViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showExportDialog by remember { mutableStateOf(false) }
    var chartType by remember { mutableStateOf(ChartType.BAR) }

    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    val periods = listOf(L.s("week"), L.s("month"), L.s("year"))

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ReportHeader(
                    onBack = onBack,
                    onRefresh = { viewModel.refresh() },
                    onExport = { showExportDialog = true },
                    topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                )
            }

            // Error banner
            if (uiState.error != null) {
                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        ErrorBanner(message = uiState.error!!, onRetry = { viewModel.refresh() })
                    }
                }
            }

            // Period selector
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    PeriodSelector(
                        periods        = periods,
                        selectedIndex  = uiState.selectedPeriod,
                        onSelect       = viewModel::setPeriod
                    )
                }
            }

            // Summary cards
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard(
                            label    = L.s("income"),
                            amount   = uiState.totalIncome.toLong(),
                            color    = Income,
                            bgColor  = Color(0xFFE0F5F0),
                            icon     = Icons.Default.TrendingUp,
                            currency = currency,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            label    = L.s("expense"),
                            amount   = uiState.totalExpense.toLong(),
                            color    = Expense,
                            bgColor  = Color(0xFFFDF0ED),
                            icon     = Icons.Default.TrendingDown,
                            currency = currency,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Balance
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    BalanceCard(
                        balance  = uiState.balance,
                        currency = currency
                    )
                }
            }

            // Trend chart
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    AppCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    L.s("trend"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                ChartTypeToggle(
                                    selectedType = chartType,
                                    onTypeSelect = { chartType = it }
                                )
                            }

                            if (uiState.isLoading) {
                                ChartSkeleton()
                            } else if (uiState.trendPoints.isEmpty()) {
                                EmptyChart()
                            } else {
                                CoordinateTrendChart(
                                    points = uiState.trendPoints,
                                    chartType = chartType
                                )
                            }

                            // Legend dots
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(color = Income,  label = L.s("income"))
                                Spacer(Modifier.width(16.dp))
                                LegendDot(color = Color(0xFF8F94FB), label = L.s("expense"))
                            }
                        }
                    }
                }
            }

            // Category breakdown
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    AppCard {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                L.s("category"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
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

@Composable
private fun ReportHeader(
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onExport: () -> Unit,
    topPadding: Dp
) {
    val headerGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8F94FB), Color(0xFF43C6AC))
    )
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
            text = L.s("reports"),
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = "Refresh",
                tint = Color.White
            )
        }
        Spacer(Modifier.width(12.dp))
        IconButton(
            onClick = onExport,
            modifier = Modifier
                .padding(end = 10.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                Icons.Default.FileDownload,
                contentDescription = "Export",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun PeriodSelector(
    periods: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        periods.forEachIndexed { index, period ->
            val selected = selectedIndex == index
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) Color(0xFF8F94FB) else Color(0xFFEDEBF6))
                    .clickable { onSelect(index) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = period,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (selected) Color.White
                                else Color(0xFF8C8AAA),
                        fontWeight = FontWeight.Bold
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
    bgColor: Color,
    icon: ImageVector,
    currency: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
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
    val statusIcon = if (positive) Icons.Default.TrendingUp else Icons.Default.TrendingDown

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        color    = MaterialTheme.colorScheme.surface,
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
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, color, RoundedCornerShape(16.dp))
                    .background(color.copy(0.08f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(14.dp)
                    )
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
}

@Composable
private fun ChartTypeToggle(
    selectedType: ChartType,
    onTypeSelect: (ChartType) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFEDEBF6))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (selectedType == ChartType.BAR) Color(0xFF8F94FB) else Color.Transparent)
                .clickable { onTypeSelect(ChartType.BAR) }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = L.s("chart_bar"),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedType == ChartType.BAR) Color.White else Color(0xFF8C8AAA),
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (selectedType == ChartType.LINE) Color(0xFF8F94FB) else Color.Transparent)
                .clickable { onTypeSelect(ChartType.LINE) }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = L.s("chart_line"),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selectedType == ChartType.LINE) Color.White else Color(0xFF8C8AAA),
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun CoordinateTrendChart(points: List<TrendPoint>, chartType: ChartType) {
    val density = LocalDensity.current
    
    // Find the max value to scale Y axis
    val maxVal = points.maxOfOrNull { maxOf(it.income, it.expense) }?.toDouble() ?: 0.0
    val chartMax = if (maxVal > 0) maxVal else 120000.0

    fun formatYAxisLabel(value: Double): String {
        return when {
            value >= 1_000_000 -> "${(value / 1_000_000).toInt()}M"
            value >= 1_000 -> "${(value / 1_000).toInt()}k"
            else -> value.toInt().toString()
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .padding(top = 10.dp)
    ) {
        val canvasW = size.width
        val canvasH = size.height

        val paddingLeft = 45.dp.toPx()
        val paddingBottom = 22.dp.toPx()
        val paddingTop = 10.dp.toPx()
        val paddingRight = 10.dp.toPx()

        val chartW = canvasW - paddingLeft - paddingRight
        val chartH = canvasH - paddingTop - paddingBottom
        val bottomY = canvasH - paddingBottom

        // Draw horizontal grid lines (4 intervals)
        val strokeEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        val gridColor = Color.LightGray.copy(alpha = 0.35f)
        val gridStroke = 1.dp.toPx()

        for (i in 0..4) {
            val ratio = i / 4f
            val y = bottomY - (chartH * ratio)
            
            // Draw grid line
            drawLine(
                color = gridColor,
                start = androidx.compose.ui.geometry.Offset(paddingLeft, y),
                end = androidx.compose.ui.geometry.Offset(canvasW - paddingRight, y),
                strokeWidth = gridStroke,
                pathEffect = strokeEffect
            )

            // Draw Y-axis label text
            val labelVal = chartMax * ratio
            val textPaint = Paint().apply {
                color = android.graphics.Color.parseColor("#8C8AAA")
                textSize = 9.dp.toPx()
                textAlign = Paint.Align.LEFT
            }
            drawContext.canvas.nativeCanvas.drawText(
                formatYAxisLabel(labelVal),
                8.dp.toPx(),
                y + 3.dp.toPx(),
                textPaint
            )
        }

        // Draw vertical grid lines & X-axis date labels
        val count = points.size
        if (count > 0) {
            val stepX = chartW / (count - 1).coerceAtLeast(1)
            points.forEachIndexed { index, p ->
                val x = paddingLeft + index * stepX
                
                // Vertical grid line
                drawLine(
                    color = gridColor,
                    start = androidx.compose.ui.geometry.Offset(x, paddingTop),
                    end = androidx.compose.ui.geometry.Offset(x, bottomY),
                    strokeWidth = gridStroke,
                    pathEffect = strokeEffect
                )

                // Date Label on X-axis
                val textPaint = Paint().apply {
                    color = android.graphics.Color.parseColor("#8C8AAA")
                    textSize = 8.5.dp.toPx()
                    textAlign = Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(
                    p.label,
                    x,
                    canvasH - 3.dp.toPx(),
                    textPaint
                )
            }

            // Draw Chart Data
            if (chartType == ChartType.BAR) {
                // Side-by-side columns
                val colSpacing = 2.dp.toPx()
                val barW = (stepX * 0.45f - colSpacing) / 2
                points.forEachIndexed { index, p ->
                    val xCenter = paddingLeft + index * stepX

                    // Income Column (Green)
                    val incHeight = (chartH * (p.income / chartMax)).toFloat().coerceAtLeast(2.dp.toPx())
                    val incLeft = xCenter - barW - colSpacing / 2
                    val incTop = bottomY - incHeight
                    drawRoundRect(
                        color = Income,
                        topLeft = androidx.compose.ui.geometry.Offset(incLeft, incTop),
                        size = androidx.compose.ui.geometry.Size(barW, incHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Expense Column (Purple/Blue)
                    val expHeight = (chartH * (p.expense / chartMax)).toFloat().coerceAtLeast(2.dp.toPx())
                    val expLeft = xCenter + colSpacing / 2
                    val expTop = bottomY - expHeight
                    drawRoundRect(
                        color = Color(0xFF8F94FB),
                        topLeft = androidx.compose.ui.geometry.Offset(expLeft, expTop),
                        size = androidx.compose.ui.geometry.Size(barW, expHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            } else {
                // Curved or smooth line paths
                val incomePath = androidx.compose.ui.graphics.Path()
                val expensePath = androidx.compose.ui.graphics.Path()

                points.forEachIndexed { index, p ->
                    val x = paddingLeft + index * stepX
                    val incY = bottomY - (chartH * (p.income / chartMax)).toFloat()
                    val expY = bottomY - (chartH * (p.expense / chartMax)).toFloat()

                    if (index == 0) {
                        incomePath.moveTo(x, incY)
                        expensePath.moveTo(x, expY)
                    } else {
                        incomePath.lineTo(x, incY)
                        expensePath.lineTo(x, expY)
                    }

                    // Draw dot anchors
                    drawCircle(color = Income, radius = 3.5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, incY))
                    drawCircle(color = Color(0xFF8F94FB), radius = 3.5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, expY))
                }

                // Stroke Paths
                drawPath(
                    path = incomePath,
                    color = Income,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawPath(
                    path = expensePath,
                    color = Color(0xFF8F94FB),
                    style = Stroke(width = 2.5.dp.toPx())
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
                .clip(CircleShape)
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
private fun GradientProgressBar(percentage: Float) {
    val progressBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8F94FB), Color(0xFF00CEC9))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFEDEBF6))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(percentage.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(progressBrush)
        )
    }
}

@Composable
private fun CategoryBreakdownRow(
    name: String,
    amount: Long,
    percentage: Float,
    currency: String
) {
    val icon = categoryIconForName(name)
    val containerColor = when {
        name.contains("Ăn") || name.contains("Food") -> Color(0xFFFFEDE5)
        name.contains("Đi lại") || name.contains("Transport") -> Color(0xFFE0F5F0)
        name.contains("Mua sắm") || name.contains("Shopping") -> Color(0xFFEDE9FF)
        else -> Color(0xFFF3F2FA)
    }
    val iconColor = when {
        name.contains("Ăn") || name.contains("Food") -> Color(0xFFFD7B4A)
        name.contains("Đi lại") || name.contains("Transport") -> Color(0xFF00B894)
        name.contains("Mua sắm") || name.contains("Shopping") -> Color(0xFF6C5CE7)
        else -> Color(0xFF8C8AAA)
    }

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
                AppIconBadge(
                    icon = icon,
                    size = 40.dp,
                    iconSize = 18.dp,
                    containerColor = containerColor,
                    iconColor = iconColor,
                    shape = CircleShape
                )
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
                    text  = "${(percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        GradientProgressBar(percentage = percentage)
    }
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
            Text(L.s("export_data"), style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    L.s("export_format_desc"),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                ExportOption(
                    icon     = Icons.Default.TableChart,
                    label    = L.s("export_excel"),
                    subtitle = L.s("export_excel_desc"),
                    color    = Income,
                    onClick  = onExportExcel
                )
                ExportOption(
                    icon     = Icons.Default.PictureAsPdf,
                    label    = L.s("export_pdf"),
                    subtitle = L.s("export_pdf_desc"),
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
    icon: ImageVector,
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
        AppIconBadge(
            icon = icon,
            size = 40.dp,
            iconSize = 22.dp,
            containerColor = color.copy(alpha = 0.12f),
            iconColor = color
        )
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
