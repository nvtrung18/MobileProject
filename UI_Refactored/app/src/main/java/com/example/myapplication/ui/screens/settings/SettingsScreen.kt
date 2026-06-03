package com.example.myapplication.ui.screens.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.L

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/settings/SettingsScreen.kt
 *
 * Màn hình cài đặt & thông tin người dùng.
 * API: GET/PUT /api/User/Update
 */

@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToPassword: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showLogoutDialog   by remember { mutableStateOf(false) }
    var showThemeDialog    by remember { mutableStateOf(false) }
    var showLangDialog     by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showVersionDialog  by remember { mutableStateOf(false) }
    var showPrivacyDialog  by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userName  = uiState.fullName.ifBlank { "Người dùng" }
    val userEmail = uiState.email
    val userJob   = "Thành viên"

    // Navigate to login after logout
    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) onLogout()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 32.dp)
        ) {
            // ── Profile header ────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 32.dp,
                                bottomEnd = 32.dp
                            )
                        )
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF8B7FE8),
                                    Color(0xFF4ECDC4)
                                )
                            )
                        )
                        .padding(horizontal = 24.dp)
                        .padding(top = padding.calculateTopPadding() + 24.dp, bottom = 32.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (userName.isNotEmpty()) userName.first().toString() else "U",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = Color.White,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            )
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.8f))
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = userJob,
                                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }

            // ── Account section ───────────────────────────────────────────────────
            item {
                SettingsGroup(title = L.s("profile")) {
                    SettingsItem(
                        icon = Icons.Rounded.ManageAccounts,
                        label = L.s("edit_profile"),
                        onClick = { onNavigateToProfile() }
                    )
                    SettingsItem(
                        icon = Icons.Rounded.LockReset,
                        label = L.s("change_password"),
                        onClick = { onNavigateToPassword() }
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }

            // ── Preferences ────────────────────────────────────────────────────────
            item {
                SettingsGroup(title = L.s("theme")) {
                    SettingsItem(
                        icon = Icons.Rounded.Palette,
                        label = L.s("theme"),
                        subtitle = when(uiState.theme) {
                            "light" -> if (uiState.language == "vi") "Sáng" else "Light"
                            "dark" -> if (uiState.language == "vi") "Tối" else "Dark"
                            else -> if (uiState.language == "vi") "Theo hệ thống" else "System"
                        },
                        onClick = { showThemeDialog = true }
                    )
                    SettingsToggleItem(
                        icon = Icons.Rounded.NotificationsActive,
                        label = "Thông báo",
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                    SettingsItem(
                        icon = Icons.Rounded.Translate,
                        label = L.s("language"),
                        subtitle = if (uiState.language == "vi") "Tiếng Việt" else "English",
                        onClick = { showLangDialog = true }
                    )
                    SettingsItem(
                        icon = Icons.Rounded.CurrencyExchange,
                        label = L.s("currency"),
                        subtitle = uiState.currency,
                        onClick = { showCurrencyDialog = true }
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }

            // ── About ─────────────────────────────────────────────────────────────
            item {
                SettingsGroup(title = L.s("version")) {
                    SettingsItem(
                        icon = Icons.Rounded.Info,
                        label = L.s("version"),
                        subtitle = "1.0.0",
                        onClick = { showVersionDialog = true }
                    )
                    SettingsItem(
                        icon = Icons.Rounded.Shield,
                        label = L.s("privacy"),
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }

            // ── Logout ────────────────────────────────────────────────────────────
            item {
                Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)) {
                    OutlineButton(
                        text = L.s("logout"),
                        onClick = { showLogoutDialog = true },
                        color = Expense,
                        icon = androidx.compose.material.icons.Icons.Rounded.ExitToApp
                    )
                }
            }
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────────

    if (showThemeDialog) {
        SelectionDialog(
            title = "Chọn giao diện",
            options = listOf("system" to "Theo hệ thống", "light" to "Sáng", "dark" to "Tối"),
            currentValue = uiState.theme,
            onSelect = { viewModel.setTheme(it); showThemeDialog = false },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showLangDialog) {
        SelectionDialog(
            title = "Chọn ngôn ngữ",
            options = listOf("vi" to "Tiếng Việt", "en" to "English"),
            currentValue = uiState.language,
            onSelect = {
                viewModel.setLanguage(it)
                showLangDialog = false
                // Recreate activity to apply locale immediately
                (context as? android.app.Activity)?.recreate()
            },
            onDismiss = { showLangDialog = false }
        )
    }

    if (showCurrencyDialog) {
        SelectionDialog(
            title = "Chọn tiền tệ",
            options = listOf("VND" to "VND (₫)", "USD" to "USD ($)", "EUR" to "EUR (€)"),
            currentValue = uiState.currency,
            onSelect = { viewModel.setCurrency(it); showCurrencyDialog = false },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showVersionDialog) {
        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            icon = {
                Icon(Icons.Rounded.Info, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp))
            },
            title = { Text("Thông tin ứng dụng", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DialogInfoRow(icon = Icons.Rounded.Smartphone, text = "Tên: Spending App")
                    DialogInfoRow(icon = Icons.Rounded.NewReleases, text = "Phiên bản: 1.0.0")
                    DialogInfoRow(icon = Icons.Rounded.Code, text = "Phát triển bởi: Dev Team")
                    DialogInfoRow(icon = Icons.Rounded.CalendarMonth, text = "Cập nhật: 05/2026")
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) {
                    Text("Đóng", color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = {
                Icon(Icons.Rounded.Shield, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp))
            },
            title = { Text("Chính sách bảo mật", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialogInfoRow(icon = Icons.Rounded.Lock, text = "Dữ liệu của bạn được mã hóa và bảo vệ an toàn.")
                    DialogInfoRow(icon = Icons.Rounded.VisibilityOff, text = "Chúng tôi không chia sẻ thông tin cá nhân với bên thứ ba.")
                    DialogInfoRow(icon = Icons.Rounded.AdminPanelSettings, text = "Bạn có toàn quyền truy cập, sửa và xóa dữ liệu của mình.")
                    DialogInfoRow(icon = Icons.Rounded.Email, text = "Liên hệ: support@spendingapp.vn", isSubtle = true)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Đã hiểu", color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Expense, modifier = Modifier.size(32.dp))
            },
            title = { Text("Đăng xuất?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Bạn có chắc muốn đăng xuất không?", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; viewModel.logout() }) {
                    Text("Đăng xuất", color = Expense, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Huỷ") }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun DialogInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    isSubtle: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSubtle) MaterialTheme.colorScheme.onSurfaceVariant
                   else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = if (isSubtle)
                MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            else
                MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
        )
    }
}

@Composable
private fun SelectionDialog(
    title: String,
    options: List<Pair<String, String>>,
    currentValue: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column {
                options.forEach { (key, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(key) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                        RadioButton(selected = key == currentValue, onClick = { onSelect(key) })
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    label: String,
    subtitle: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    )
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}