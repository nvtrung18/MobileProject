package com.example.myapplication.ui.screens.scanner

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.myapplication.data.network.model.ParseReceiptResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.google.accompanist.permissions.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(
    onBack: () -> Unit = {},
    onSaveSuccess: () -> Unit = {},
    viewModel: ScannerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    // Gallery picker
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedUri = it
            runOcrOnUri(context, it) { text -> viewModel.parseOcrText(text) }
        }
    }

    // Camera capture output file
    val photoFile = remember { File(context.cacheDir, "receipt_${System.currentTimeMillis()}.jpg") }
    val imageCapture = remember { ImageCapture.Builder().build() }

    // Navigate on saved
    LaunchedEffect(uiState) {
        if (uiState is ScannerUiState.Saved) {
            viewModel.reset()
            onSaveSuccess()
        }
    }
    
    // Get currency setting
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        topBar = { AppTopBar(title = "Quét hoá đơn", onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {

                // ── Idle: camera preview + buttons ────────────────────────────
                is ScannerUiState.Idle -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Camera preview
                        Box(
                            modifier = Modifier.fillMaxWidth().height(320.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF1A1830)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cameraPermission.status.isGranted) {
                                CameraPreview(imageCapture)
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(200.dp).border(
                                            width = 3.dp,
                                            brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    )
                                    Text(
                                        "Đặt hoá đơn vào khung",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f))
                                    )
                                }
                            }
                        }

                        // Tips
                        AppCard(backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text("Mẹo quét hiệu quả:", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.primary))
                                }
                                listOf("Đặt hoá đơn phẳng và đủ sáng", "Đảm bảo toàn bộ hoá đơn nằm trong khung", "Giữ máy ổn định khi quét")
                                    .forEach { tip ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                            Text("•", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary))
                                            Text(tip, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface))
                                        }
                                    }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PrimaryButton(
                                text = "📷 Chụp & quét",
                                onClick = {
                                    if (cameraPermission.status.isGranted) {
                                        captureAndOcr(context, imageCapture, photoFile) { text ->
                                            viewModel.parseOcrText(text)
                                        }
                                    } else {
                                        cameraPermission.launchPermissionRequest()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant).clickable { galleryLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Photo, contentDescription = "Chọn ảnh", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }

                // ── Parsing ───────────────────────────────────────────────────
                is ScannerUiState.Parsing -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(40.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(64.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 6.dp)
                            Text("Đang phân tích hoá đơn...", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface), textAlign = TextAlign.Center)
                            Text("AI đang đọc và xử lý dữ liệu từ ảnh của bạn", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), textAlign = TextAlign.Center)
                        }
                    }
                }

                // ── Result ────────────────────────────────────────────────────
                is ScannerUiState.Result -> ScanResultView(
                    result   = state.data,
                    imageUri = selectedUri,
                    currency = currency,
                    onSave   = { viewModel.saveTransaction(state.data) },
                    onRescan = { selectedUri = null; viewModel.reset() }
                )

                // ── Saving ────────────────────────────────────────────────────
                is ScannerUiState.Saving -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text("Đang lưu giao dịch...", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface))
                        }
                    }
                }

                // ── Error ─────────────────────────────────────────────────────
                is ScannerUiState.Error -> ScanErrorView(message = state.message, onRetry = { viewModel.reset() })

                else -> {}
            }
        }
    }
}

// ── Camera preview composable ─────────────────────────────────────────────────

@Composable
private fun CameraPreview(imageCapture: ImageCapture) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

// ── OCR helpers ───────────────────────────────────────────────────────────────

private fun captureAndOcr(
    context: Context,
    imageCapture: ImageCapture,
    file: File,
    onText: (String) -> Unit
) {
    val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
    imageCapture.takePicture(
        outputOptions,
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                runOcrOnUri(context, Uri.fromFile(file), onText)
            }
            override fun onError(exc: ImageCaptureException) {
                onText("") // triggers error state
            }
        }
    )
}

private fun runOcrOnUri(context: Context, uri: Uri, onText: (String) -> Unit) {
    try {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { result -> onText(result.text) }
            .addOnFailureListener { onText("") }
    } catch (_: Exception) { onText("") }
}

// ── Result UI ─────────────────────────────────────────────────────────────────

@Composable
private fun ScanResultView(
    result: ParseReceiptResponse,
    imageUri: Uri?,
    currency: String,
    onSave: () -> Unit,
    onRescan: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Confidence banner
        val (bannerColor, bannerIcon, bannerText) = when (result.confidence) {
            "HIGH"   -> Triple(Income.copy(alpha = 0.15f),  Icons.Default.CheckCircle, "Nhận diện chính xác cao")
            "MEDIUM" -> Triple(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), Icons.Default.Info, "Nhận diện ở mức trung bình — kiểm tra lại số tiền")
            else     -> Triple(Expense.copy(alpha = 0.15f), Icons.Default.Warning, "Độ chính xác thấp — vui lòng kiểm tra kỹ")
        }
        val bannerFg = when (result.confidence) { "HIGH" -> Income; "LOW" -> Expense; else -> MaterialTheme.colorScheme.primary }

        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bannerColor).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(bannerIcon, contentDescription = null, tint = bannerFg, modifier = Modifier.size(24.dp))
            Text(bannerText, style = MaterialTheme.typography.titleSmall.copy(color = bannerFg, fontWeight = FontWeight.SemiBold))
        }

        // Thumbnail
        imageUri?.let {
            AsyncImage(model = it, contentDescription = "Ảnh hoá đơn",
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)))
        }

        // Fields
        AppCard {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text("Thông tin giao dịch", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface), modifier = Modifier.padding(bottom = 12.dp))
                ResultRow("Danh mục",  result.categoryHint ?: "—")
                ResultRow("Loại",      if (result.type.uppercase().contains("INCOME") || result.type.contains("Thu nhập")) "Thu nhập" else "Chi tiêu")
                ResultRow("Tổng tiền", result.amount?.let { formatAmountFull(it.toLong(), currency) } ?: "—", if (result.type.uppercase().contains("INCOME") || result.type.contains("Thu nhập")) Income else Expense)
                ResultRow("Ngày",      result.date ?: "—")
                ResultRow("Ghi chú",   result.note ?: "—")
            }
        }

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(text = "Lưu giao dịch", onClick = onSave, modifier = Modifier.weight(1f))
            OutlineButton(text = "Quét lại", onClick = onRescan, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(color = if (valueColor == MaterialTheme.colorScheme.onSurface) MaterialTheme.colorScheme.onSurface else valueColor, fontWeight = FontWeight.Medium))
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
}

@Composable
private fun ScanErrorView(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(40.dp)) {
            Text("❌", fontSize = 56.sp, textAlign = TextAlign.Center)
            Text("Không nhận diện được hoá đơn", style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface), textAlign = TextAlign.Center)
            Text(message, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            PrimaryButton(text = "Thử lại", onClick = onRetry)
        }
    }
}