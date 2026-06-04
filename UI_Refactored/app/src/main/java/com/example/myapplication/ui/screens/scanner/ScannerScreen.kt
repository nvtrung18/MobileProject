package com.example.myapplication.ui.screens.scanner

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
            bitmapFromUri(context, it)?.let { bitmap ->
                viewModel.parseReceiptImage(bitmap)
            } ?: viewModel.parseOcrText("")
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
        topBar = {
            ScannerTopBar(onBackClick = onBack)
        },
        containerColor = Color.Black
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {

                // ── Idle: camera preview + buttons ────────────────────────────
                is ScannerUiState.Idle -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Camera preview viewfinder area
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0F0E17)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cameraPermission.status.isGranted) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    CameraPreview(imageCapture)
                                    
                                    // Bounded viewfinder with grid lines and corners
                                    BoxWithConstraints(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val w = maxWidth
                                        val h = maxHeight
                                        val cutoutW = w * 0.82f
                                        val cutoutH = h * 0.72f

                                        // Camera crop overlay background mask
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val wPx = size.width
                                            val hPx = size.height
                                            val cutoutWPx = wPx * 0.82f
                                            val cutoutHPx = hPx * 0.72f
                                            val leftPx = (wPx - cutoutWPx) / 2
                                            val topPx = (hPx - cutoutHPx) / 2

                                            // Draw translucent margins around the viewfinder box
                                            drawRect(color = Color.Black.copy(alpha = 0.55f), topLeft = Offset(0f, 0f), size = Size(wPx, topPx))
                                            drawRect(color = Color.Black.copy(alpha = 0.55f), topLeft = Offset(0f, topPx + cutoutHPx), size = Size(wPx, hPx - (topPx + cutoutHPx)))
                                            drawRect(color = Color.Black.copy(alpha = 0.55f), topLeft = Offset(0f, topPx), size = Size(leftPx, cutoutHPx))
                                            drawRect(color = Color.Black.copy(alpha = 0.55f), topLeft = Offset(leftPx + cutoutWPx, topPx), size = Size(wPx - (leftPx + cutoutWPx), cutoutHPx))
                                        }

                                        // Viewfinder box containing grid lines & corner brackets
                                        Box(
                                            modifier = Modifier
                                                .size(width = cutoutW, height = cutoutH)
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val wPx = size.width
                                                val hPx = size.height
                                                
                                                // 1. Draw 3x3 grid lines (thin white)
                                                val gridStroke = 0.5.dp.toPx()
                                                val gridColor = Color.White.copy(alpha = 0.3f)
                                                
                                                drawLine(color = gridColor, start = Offset(wPx / 3f, 0f), end = Offset(wPx / 3f, hPx), strokeWidth = gridStroke)
                                                drawLine(color = gridColor, start = Offset(2f * wPx / 3f, 0f), end = Offset(2f * wPx / 3f, hPx), strokeWidth = gridStroke)
                                                drawLine(color = gridColor, start = Offset(0f, hPx / 3f), end = Offset(wPx, hPx / 3f), strokeWidth = gridStroke)
                                                drawLine(color = gridColor, start = Offset(0f, 2f * hPx / 3f), end = Offset(wPx, 2f * hPx / 3f), strokeWidth = gridStroke)
                                                
                                                // 2. Draw 4 corners (cyan brackets)
                                                val cornerLen = 22.dp.toPx()
                                                val cornerStroke = 3.dp.toPx()
                                                val cyanColor = Color(0xFF00CEC9)
                                                
                                                // Top-Left corner
                                                drawLine(color = cyanColor, start = Offset(0f, 0f), end = Offset(cornerLen, 0f), strokeWidth = cornerStroke)
                                                drawLine(color = cyanColor, start = Offset(0f, 0f), end = Offset(0f, cornerLen), strokeWidth = cornerStroke)

                                                // Top-Right corner
                                                drawLine(color = cyanColor, start = Offset(wPx, 0f), end = Offset(wPx - cornerLen, 0f), strokeWidth = cornerStroke)
                                                drawLine(color = cyanColor, start = Offset(wPx, 0f), end = Offset(wPx, cornerLen), strokeWidth = cornerStroke)

                                                // Bottom-Left corner
                                                drawLine(color = cyanColor, start = Offset(0f, hPx), end = Offset(cornerLen, hPx), strokeWidth = cornerStroke)
                                                drawLine(color = cyanColor, start = Offset(0f, hPx), end = Offset(0f, hPx - cornerLen), strokeWidth = cornerStroke)

                                                // Bottom-Right corner
                                                drawLine(color = cyanColor, start = Offset(wPx, hPx), end = Offset(wPx - cornerLen, hPx), strokeWidth = cornerStroke)
                                                drawLine(color = cyanColor, start = Offset(wPx, hPx), end = Offset(wPx, hPx - cornerLen), strokeWidth = cornerStroke)
                                            }

                                            // Center indicator box
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color.Black.copy(alpha = 0.6f))
                                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PhotoCamera,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.8f),
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                    Text(
                                                        text = "Đặt hóa đơn vào khung",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            color = Color.White.copy(alpha = 0.9f),
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    )
                                                }
                                            }

                                            // Scanning line animation
                                            val infiniteTransition = rememberInfiniteTransition(label = "scanner")
                                            val scanProgress by infiniteTransition.animateFloat(
                                                initialValue = 0f,
                                                targetValue = 1f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(durationMillis = 2000, easing = LinearEasing),
                                                    repeatMode = RepeatMode.Reverse
                                                ),
                                                label = "scanLine"
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(16.dp))
                                            ) {
                                                // Scan progress glow overlay
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(cutoutH * 0.25f)
                                                        .offset(y = cutoutH * scanProgress - (cutoutH * 0.125f))
                                                        .background(
                                                            brush = Brush.verticalGradient(
                                                                colors = listOf(
                                                                    Color.Transparent,
                                                                    Color(0xFF00CEC9).copy(alpha = 0.05f),
                                                                    Color(0xFF00CEC9).copy(alpha = 0.2f),
                                                                    Color.Transparent
                                                                )
                                                            )
                                                        )
                                                )

                                                // Scanning laser line
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(2.5.dp)
                                                        .offset(y = cutoutH * scanProgress)
                                                        .background(
                                                            brush = Brush.horizontalGradient(
                                                                colors = listOf(
                                                                    Color.Transparent,
                                                                    Color(0xFF00CEC9),
                                                                    Color(0xFF00CEC9),
                                                                    Color.Transparent
                                                                )
                                                            )
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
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

                        // Guidance chip
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, Color(0xFF00B894).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                .background(Color(0xFF00B894).copy(alpha = 0.12f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF00B894),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Đặt phẳng, đủ sáng, giữ ổn định",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF00B894),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Bottom camera controllers row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Gallery button
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clickable { galleryLauncher.launch("image/*") }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1E1E2A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Photo,
                                        contentDescription = "Chọn ảnh",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "Thư viện",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }

                            // Center: Shutter Button
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(4.dp, Color(0xFF6C5CE7).copy(alpha = 0.5f), CircleShape)
                                    .clickable {
                                        if (cameraPermission.status.isGranted) {
                                            captureAndAnalyze(context, imageCapture, photoFile) { uri, bitmap ->
                                                selectedUri = uri
                                                viewModel.parseReceiptImage(bitmap)
                                            }
                                        } else {
                                            cameraPermission.launchPermissionRequest()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Chụp hình",
                                    tint = Color(0xFF6C5CE7),
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            // Right: Flash Toggle Button
                            var isFlashOn by remember { mutableStateOf(false) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clickable {
                                        isFlashOn = !isFlashOn
                                        imageCapture.flashMode = if (isFlashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1E1E2A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                        contentDescription = "Bật/Tắt flash",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = if (isFlashOn) "Tắt flash" else "Bật flash",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                )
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

// ── Camera preview top bar ────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScannerTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Quét hóa đơn",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Trở về",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black,
            titleContentColor = Color.White
        )
    )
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

private fun captureAndAnalyze(
    context: Context,
    imageCapture: ImageCapture,
    file: File,
    onImage: (Uri, Bitmap) -> Unit
) {
    val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
    imageCapture.takePicture(
        outputOptions,
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val uri = Uri.fromFile(file)
                val bitmap = bitmapFromUri(context, uri)
                if (bitmap != null) onImage(uri, bitmap)
            }
            override fun onError(exc: ImageCaptureException) {
            }
        }
    )
}

private fun bitmapFromUri(context: Context, uri: Uri): Bitmap? =
    runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        }
    }.getOrNull()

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
