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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle


/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/report/ReportScreen.kt
 *
 * Màn hình báo cáo chi tiêu, biểu đồ, và xuất file.
 * API: GET /api/Transactions/GetAll | GET /api/Reports/exportexcel | GET /api/Reports/export-pdf
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit = {},
    viewModel: ReportViewModel = viewModel()
) {
    var showExportDialog by remember { mutableStateOf(false) }

    val reportData by viewModel.reportData.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()

    val periods = listOf("Tuần", "Tháng", "Năm")

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Báo cáo".tr,
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Xuất file", tint = Primary)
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
                                .background(if (selectedPeriod == index) Primary else Color.Transparent)
                                .clickable { viewModel.selectPeriod(index) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selectedPeriod == index) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // ── Summary cards ─────────────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryReportCard("Thu nhập", reportData.totalIncome, Income, "📈", modifier = Modifier.weight(1f))
                    SummaryReportCard("Chi tiêu", reportData.totalExpense, Expense, "📉", modifier = Modifier.weight(1f))
                }
            }

            // Balance
            item {
                AppCard(backgroundColor = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Số dư cuối kỳ".tr, style = MaterialTheme.typography.bodyMedium.copy(color = Primary))
                            Text(
                                text = formatCurrencyFull(reportData.balance),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = if (reportData.balance >= 0) Income else Expense,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = if (reportData.balance >= 0) "✅ Tốt" else "⚠️ Cẩn thận",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // ── Bar chart ─────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Chi tiêu theo ngày (7 ngày gần nhất)".tr, style = MaterialTheme.typography.titleMedium)
                        SimpleBarChart(reportData.dailySpending)
                    }
                }
            }

            // ── Category breakdown ────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = "Theo danh mục".tr)
                        if (reportData.categoryBreakdown.isEmpty()) {
                            Text(
                                text = "Không có dữ liệu trong khoảng thời gian này".tr,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 16.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            reportData.categoryBreakdown.forEach { item ->
                                CategoryBreakdownRow(
                                    category = item.category,
                                    amount = item.amount,
                                    percentage = item.percentage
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
            onExportExcel = {
                //  GET /api/Reports/exportexcel
                showExportDialog = false
            },
            onExportPDF = {
                // GET /api/Reports/export-pdf
                showExportDialog = false
            }
        )
    }
}

@Composable
private fun SummaryReportCard(
    label: String,
    amount: Long,
    color: Color,
    emoji: String,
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
                Text(text = emoji, fontSize = 16.sp)
                Text(text = label, style = MaterialTheme.typography.labelMedium.copy(color = color))
            }
            Text(
                text = formatCurrency(amount),
                style = MaterialTheme.typography.titleLarge.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun SimpleBarChart(values: List<Float>) {
    // Mock weekly data
    val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    // If we have fewer than 7 values, we pad it or just use what we have.
    // The ViewModel provides 7 values.
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEachIndexed { index, day ->
            val value = values.getOrElse(index) { 0f }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight(value.coerceIn(0.01f, 1f)) // Show at least a tiny bit if > 0
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (value > 0 && value == values.maxOrNull()) Primary
                            else Primary.copy(alpha = 0.4f)
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(text = day, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}


@Composable
private fun CategoryBreakdownRow(
    category: CategoryInfo,
    amount: Long,
    percentage: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = category.emoji, fontSize = 18.sp)
                Text(text = category.name, style = MaterialTheme.typography.bodyMedium)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${(percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Text(
                    text = formatCurrency(amount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Expense,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = category.color,
            trackColor = MaterialTheme.colorScheme.outlineVariant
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
        title = {
            Text("Xuất báo cáo".tr, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Chọn định dạng file bạn muốn xuất:".tr,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                ExportOption(
                    emoji = "📊",
                    label = "Xuất file Excel (.xlsx)".tr,
                    subtitle = "Dữ liệu dạng bảng, dễ chỉnh sửa".tr,
                    color = Income,
                    onClick = onExportExcel
                )
                ExportOption(
                    emoji = "📄",
                    label = "Xuất file PDF".tr,
                    subtitle = "Báo cáo hoàn chỉnh, dùng để in".tr,
                    color = Expense,
                    onClick = onExportPDF
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Huỷ".tr) }
        },
        shape = RoundedCornerShape(24.dp),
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Column {
            Text(text = label, style = MaterialTheme.typography.titleSmall.copy(color = color))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = color)
    }
}