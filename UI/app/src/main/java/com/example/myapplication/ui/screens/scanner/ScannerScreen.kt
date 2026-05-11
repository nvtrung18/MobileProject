package com.example.myapplication.ui.screens.scanner

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/scanner/ScannerScreen.kt
 *
 * Màn hình quét hóa đơn bằng camera hoặc chọn ảnh.
 * API: POST /api/Image/imageUpload
 * Flow: Chụp/Chọn ảnh → Upload → AI xử lý → Hiển thị kết quả → Xác nhận lưu
 */

enum class ScanState { IDLE, SCANNING, RESULT, ERROR }

data class ScanResult(
    val category: CategoryInfo,
    val amount: Long,
    val note: String,
    val date: String
)

@Composable
fun ScannerScreen(
    onBack: () -> Unit = {},
    onSaveSuccess: () -> Unit = {}
) {
    var scanState by remember { mutableStateOf(ScanState.IDLE) }
    var scanResult by remember { mutableStateOf<ScanResult?>(null) }

    // Mock scan result
    val mockResult = ScanResult(
        category = defaultCategories[3], // Y tế
        amount = 285_000,
        note = "Nhà thuốc An Khang - Thuốc cảm cúm",
        date = "13/04/2026"
    )

    Scaffold(
        topBar = { AppTopBar(title = "Quét hoá đơn".tr, onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (scanState) {
                ScanState.IDLE -> ScannerIdleView(
                    onCameraClick = {
                        scanState = ScanState.SCANNING
                        // TODO: launch camera intent
                        // Simulate scan
                        scanState = ScanState.RESULT
                        scanResult = mockResult
                    },
                    onGalleryClick = {
                        scanState = ScanState.SCANNING
                        // TODO: launch gallery picker
                        scanState = ScanState.RESULT
                        scanResult = mockResult
                    }
                )

                ScanState.SCANNING -> ScanningView()

                ScanState.RESULT -> scanResult?.let { result ->
                    ScanResultView(
                        result = result,
                        onSave = {
                            // TODO: POST /api/Transactions/Create với data từ scan
                            onSaveSuccess()
                        },
                        onRescan = {
                            scanState = ScanState.IDLE
                            scanResult = null
                        }
                    )
                }

                ScanState.ERROR -> ScanErrorView(
                    onRetry = { scanState = ScanState.IDLE }
                )
            }
        }
    }
}

@Composable
private fun ScannerIdleView(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Camera viewfinder placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1A1830)),
            contentAlignment = Alignment.Center
        ) {
            // Scanner frame overlay
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Corner brackets
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(Primary, PrimaryLight)),
                            shape = RoundedCornerShape(12.dp)
                        )
                )
                Text(
                    text = "Đặt hoá đơn vào khung".tr,
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f))
                )
            }
        }

        // Tips card
        AppCard(backgroundColor = MaterialTheme.colorScheme.primaryContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                    Text("Mẹo quét hiệu quả:".tr, style = MaterialTheme.typography.titleSmall.copy(color = Primary))
                }
                listOf(
                    "Đặt hoá đơn phẳng và đủ sáng",
                    "Đảm bảo toàn bộ hoá đơn nằm trong khung",
                    "Giữ máy ổn định khi quét"
                ).forEach { tip ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•", style = MaterialTheme.typography.bodyMedium.copy(color = Primary))
                        Text(tip, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface))
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(
                text = "📷 Chụp & quét".tr,
                onClick = onCameraClick,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onGalleryClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Photo,
                    contentDescription = "Chọn ảnh",
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ScanningView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(40.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = Primary,
                strokeWidth = 6.dp
            )
            Text(
                text = "Đang phân tích hoá đơn...".tr,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "AI đang đọc và xử lý dữ liệu từ ảnh của bạn".tr,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScanResultView(
    result: ScanResult,
    onSave: () -> Unit,
    onRescan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Success banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(IncomeLight)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Income, modifier = Modifier.size(24.dp))
            Column {
                Text("Quét thành công".tr, style = MaterialTheme.typography.titleSmall.copy(color = Income, fontWeight = FontWeight.SemiBold))
                Text("Quét hoá đơn thành công!".tr, style = MaterialTheme.typography.bodySmall.copy(color = Income))
            }
        }

        // Transaction info
        AppCard {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = "Thông tin giao dịch".tr,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                ResultRow(label = "Danh mục".tr, value = "${result.category.emoji} ${result.category.name}")
                ResultRow(label = "Loại".tr, value = "Chi tiêu")
                ResultRow(label = "Tổng tiền".tr, value = formatCurrencyFull(result.amount), valueColor = Expense)
                ResultRow(label = "Ngày".tr, value = result.date.ifEmpty { "—" })
                ResultRow(label = "Ghi chú".tr, value = result.note.ifEmpty { "—" })
            }
        }

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(
                text = "Lưu giao dịch".tr,
                onClick = onSave,
                modifier = Modifier.weight(1f)
            )
            OutlineButton(
                text = "Quét lại".tr,
                onClick = onRescan,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(color = valueColor, fontWeight = FontWeight.Medium)
        )
    }
    Divider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun ScanErrorView(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(40.dp)
        ) {
            Text("❌", fontSize = 56.sp, textAlign = TextAlign.Center)
            Text("Không nhận diện được hoá đơn".tr, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("Vui lòng thử lại với ảnh rõ hơn hoặc nhập thủ công".tr,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(text = "Thử lại".tr, onClick = onRetry)
        }
    }
}