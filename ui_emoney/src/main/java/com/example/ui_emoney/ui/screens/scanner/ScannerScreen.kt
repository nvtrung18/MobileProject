package com.example.ui_emoney.ui.screens.scanner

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui_emoney.data.network.model.ParseReceiptResponse
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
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
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        containerColor = Color.Black
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                // ── Camera scanning layout ──────────────────────────────────
                is ScannerUiState.Idle -> {
                    ScannerCameraView(
                        cameraPermission = cameraPermission,
                        imageCapture = imageCapture,
                        photoFile = photoFile,
                        context = context,
                        onBack = onBack,
                        onGalleryClick = { galleryLauncher.launch("image/*") },
                        onImageCaptured = { uri, bitmap ->
                            selectedUri = uri
                            viewModel.parseReceiptImage(bitmap)
                        }
                    )
                }

                // ── Parsing state ───────────────────────────────────────────
                is ScannerUiState.Parsing -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color(0xFF121212)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.padding(40.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(64.dp),
                                color = Color(0xFF43C6AC),
                                strokeWidth = 6.dp
                            )
                            Text(
                                "${L.s("scan_analyzing")}",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                L.s("scan_ai_reading"),
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.6f)),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // ── Result ──────────────────────────────────────────────────
                is ScannerUiState.Result -> {
                    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        Column {
                            AppTopBar(title = L.s("scan_result_title"), onBackClick = { viewModel.reset() })
                            ScanResultView(
                                result = state.data,
                                imageUri = selectedUri,
                                currency = currency,
                                onSave = { viewModel.saveTransaction(state.data) },
                                onRescan = { selectedUri = null; viewModel.reset() }
                            )
                        }
                    }
                }

                // ── Saving ──────────────────────────────────────────────────
                is ScannerUiState.Saving -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                L.s("scan_saving"),
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                            )
                        }
                    }
                }

                // ── Error ───────────────────────────────────────────────────
                is ScannerUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        ScanErrorView(message = state.message, onRetry = { viewModel.reset() })
                    }
                }

                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun ScannerCameraView(
    cameraPermission: PermissionState,
    imageCapture: ImageCapture,
    photoFile: File,
    context: Context,
    onBack: () -> Unit,
    onGalleryClick: () -> Unit,
    onImageCaptured: (Uri, Bitmap) -> Unit
) {
    var isFlashOn by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Camera preview or placeholder background
        if (cameraPermission.status.isGranted) {
            CameraPreview(imageCapture)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0C0A15))
            )
        }

        // 2. Custom Viewfinder Overlays
        val density = LocalDensity.current
        val infiniteTransition = rememberInfiniteTransition(label = "scanner")
        val scanLineProgress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scanLine"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height

            // Calculate cutout dimensions (80% of width, vertical aspect ratio)
            val cutoutW = canvasW * 0.82f
            val cutoutH = cutoutW * 1.25f

            val left = (canvasW - cutoutW) / 2
            val top = (canvasH - cutoutH) / 2 - 30.dp.toPx()
            val right = left + cutoutW
            val bottom = top + cutoutH

            // Draw dark transparent masks around cutout
            drawRect(Color.Black.copy(alpha = 0.55f), size = androidx.compose.ui.geometry.Size(canvasW, top))
            drawRect(Color.Black.copy(alpha = 0.55f), topLeft = androidx.compose.ui.geometry.Offset(0f, bottom), size = androidx.compose.ui.geometry.Size(canvasW, canvasH - bottom))
            drawRect(Color.Black.copy(alpha = 0.55f), topLeft = androidx.compose.ui.geometry.Offset(0f, top), size = androidx.compose.ui.geometry.Size(left, cutoutH))
            drawRect(Color.Black.copy(alpha = 0.55f), topLeft = androidx.compose.ui.geometry.Offset(right, top), size = androidx.compose.ui.geometry.Size(canvasW - right, cutoutH))

            // Draw grid lines inside cutout (3x3 alignment grid)
            val colW = cutoutW / 3
            val rowH = cutoutH / 3
            val gridColor = Color.White.copy(alpha = 0.2f)
            val lineStroke = 1.dp.toPx()

            drawLine(gridColor, androidx.compose.ui.geometry.Offset(left + colW, top), androidx.compose.ui.geometry.Offset(left + colW, bottom), lineStroke)
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(left + colW * 2, top), androidx.compose.ui.geometry.Offset(left + colW * 2, bottom), lineStroke)
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(left, top + rowH), androidx.compose.ui.geometry.Offset(right, top + rowH), lineStroke)
            drawLine(gridColor, androidx.compose.ui.geometry.Offset(left, top + rowH * 2), androidx.compose.ui.geometry.Offset(right, top + rowH * 2), lineStroke)

            // Draw glowing cyan corners (L-shapes)
            val cornerLen = 28.dp.toPx()
            val cornerStroke = 4.dp.toPx()
            val glowColor = Color(0xFF43C6AC)

            // Top-Left
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(left - cornerStroke/2, top), androidx.compose.ui.geometry.Offset(left + cornerLen, top), cornerStroke)
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(left, top - cornerStroke/2), androidx.compose.ui.geometry.Offset(left, top + cornerLen), cornerStroke)

            // Top-Right
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(right + cornerStroke/2, top), androidx.compose.ui.geometry.Offset(right - cornerLen, top), cornerStroke)
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(right, top - cornerStroke/2), androidx.compose.ui.geometry.Offset(right, top + cornerLen), cornerStroke)

            // Bottom-Left
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(left - cornerStroke/2, bottom), androidx.compose.ui.geometry.Offset(left + cornerLen, bottom), cornerStroke)
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(left, bottom + cornerStroke/2), androidx.compose.ui.geometry.Offset(left, bottom - cornerLen), cornerStroke)

            // Bottom-Right
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(right + cornerStroke/2, bottom), androidx.compose.ui.geometry.Offset(right - cornerLen, bottom), cornerStroke)
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(right, bottom + cornerStroke/2), androidx.compose.ui.geometry.Offset(right, bottom - cornerLen), cornerStroke)

            // Draw moving scanning laser line
            val scanY = top + (cutoutH * scanLineProgress)
            drawLine(glowColor, androidx.compose.ui.geometry.Offset(left, scanY), androidx.compose.ui.geometry.Offset(right, scanY), 2.5.dp.toPx())
        }

        // 3. Viewport labels/tips
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${L.s("scan_bill")}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
                Spacer(Modifier.weight(1.3f)) // shift center slightly
            }

            Spacer(Modifier.weight(1f))

            // "Đặt hóa đơn vào khung" visual tip card
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 260.dp) // align directly centered in viewfinder
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = L.s("scan_place_receipt"),
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )
                }
            }

            Spacer(Modifier.weight(1f))
        }

        // 4. Bottom Controls Overlay (Black Background)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black)
                .navigationBarsPadding()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status Advice Pill Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0xFF43C6AC), RoundedCornerShape(20.dp))
                    .background(Color.Black)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF43C6AC),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = L.s("scan_tip"),
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF43C6AC))
                    )
                }
            }

            // Controls Buttons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery Picker
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onGalleryClick,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Thư viện",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        L.s("scan_gallery"),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                    )
                }

                // Shutter Camera Button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable {
                                if (cameraPermission.status.isGranted) {
                                    captureAndAnalyze(context, imageCapture, photoFile) { uri, bitmap ->
                                        onImageCaptured(uri, bitmap)
                                    }
                                } else {
                                    cameraPermission.launchPermissionRequest()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Chụp",
                                tint = Color(0xFF8F94FB),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        L.s("scan_capture"),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                    )
                }

                // Flash Switch
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = { isFlashOn = !isFlashOn },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Flash",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        L.s("scan_flash"),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

// ── Camera preview composable ────────────────────────────────────────────────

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

// ── OCR helpers ──────────────────────────────────────────────────────────────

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

// ── Result UI ────────────────────────────────────────────────────────────────

@Composable
private fun ScanResultView(
    result: ParseReceiptResponse,
    imageUri: Uri?,
    currency: String,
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
        // Confidence banner
        val (bannerColor, bannerIcon, bannerText) = when (result.confidence) {
            "HIGH"   -> Triple(Income.copy(alpha = 0.15f),  Icons.Default.CheckCircle, L.s("scan_confidence_high"))
            "MEDIUM" -> Triple(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), Icons.Default.Info, L.s("scan_confidence_med"))
            else     -> Triple(Expense.copy(alpha = 0.15f), Icons.Default.Warning, L.s("scan_confidence_low"))
        }
        val bannerFg = when (result.confidence) { "HIGH" -> Income; "LOW" -> Expense; else -> MaterialTheme.colorScheme.primary }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(bannerColor)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(bannerIcon, contentDescription = null, tint = bannerFg, modifier = Modifier.size(24.dp))
            Text(bannerText, style = MaterialTheme.typography.titleSmall.copy(color = bannerFg, fontWeight = FontWeight.SemiBold))
        }

        // Thumbnail preview
        imageUri?.let {
            AsyncImage(
                model = it,
                contentDescription = L.s("scan_bill_image"),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        // Fields representation resembling physical/digital receipt
        AppCard {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = L.s("scan_tx_info"),
                    style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                ResultRow(L.s("scan_category"),  result.categoryHint ?: "—")
                ResultRow(L.s("scan_type"),      if (result.type.uppercase().contains("INCOME") || result.type.contains("Thu nhập")) L.s("scan_income_type") else L.s("scan_expense_type"))
                ResultRow(
                    L.s("scan_total"),
                    result.amount?.let { formatAmountFull(it.toLong(), currency) } ?: "—",
                    if (result.type.uppercase().contains("INCOME") || result.type.contains("Thu nhập")) Income else Expense
                )
                ResultRow(L.s("date"),      result.date ?: "—")
                ResultRow(L.s("note"),   result.note ?: "—")
            }
        }

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val primaryGradient = Brush.horizontalGradient(listOf(Color(0xFF8F94FB), Color(0xFF43C6AC)))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(primaryGradient)
                    .clickable(onClick = onSave),
                contentAlignment = Alignment.Center
            ) {
                Text(L.s("scan_save"), style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontSize = 16.sp))
            }

            OutlinedButton(
                onClick = onRescan,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(L.s("scan_rescan"), style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (valueColor == MaterialTheme.colorScheme.onSurface) MaterialTheme.colorScheme.onSurface else valueColor,
                fontWeight = FontWeight.Medium
            )
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
}

@Composable
private fun ScanErrorView(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(40.dp)
        ) {
            Text("❌", fontSize = 56.sp, textAlign = TextAlign.Center)
            Text(
                L.s("scan_error_title"),
                style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                textAlign = TextAlign.Center
            )
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(text = L.s("retry"), onClick = onRetry)
        }
    }
}
