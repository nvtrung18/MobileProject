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
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/report/ReportScreen.kt
 *
 * Màn hình báo cáo chi tiêu, biểu đồ, và xuất file.
 * API: GET /api/Transactions/GetAll | GET /api/Reports/exportexcel | GET /api/Reports/export-pdf
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(onBack: () -> Unit = {}) {
    var selectedPeriod by remember { mutableStateOf(0) }
    var showExportDialog by remember { mutableStateOf(false) }

    val periods = listOf("Tuần", "Tháng", "Năm")

    val totalIncome = 5_000_000L
    val totalExpense = 2_670_000L
    val balance = totalIncome - totalExpense

    // Category breakdown mock
    val breakdown = listOf(
        Triple(defaultCategories[0], 500_000L, 0.19f),
        Triple(defaultCategories[6], 3_000_000L, 0.45f),
        Triple(defaultCategories[1], 120_000L, 0.09f),
        Triple(defaultCategories[4], 350_000L, 0.13f),
        Triple(defaultCategories[7], 700_000L, 0.26f)
    )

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
                                .clickable { selectedPeriod = index }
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
                    SummaryReportCard("Thu nhập", totalIncome, Income, "📈", modifier = Modifier.weight(1f))
                    SummaryReportCard("Chi tiêu", totalExpense, Expense, "📉", modifier = Modifier.weight(1f))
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
                                text = formatCurrencyFull(balance),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = if (balance >= 0) Income else Expense,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = if (balance >= 0) "✅ Tốt" else "⚠️ Cẩn thận",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // ── Bar chart placeholder ─────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Chi tiêu theo ngày".tr, style = MaterialTheme.typography.titleMedium)
                        SimpleBarChart()
                    }
                }
            }

            // ── Category breakdown ────────────────────────────────────────────
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = "Theo danh mục".tr)
                        breakdown.forEach { (cat, amount, percent) ->
                            CategoryBreakdownRow(
                                category = cat,
                                amount = amount,
                                percentage = percent
                            )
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
private fun SimpleBarChart() {
    // Mock weekly data
    val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val values = listOf(0.3f, 0.6f, 0.4f, 0.8f, 0.5f, 0.9f, 0.2f)
    val maxVal = 1_000_000L

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEachIndexed { index, day ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight(values[index])
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (values[index] == values.max()) Primary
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