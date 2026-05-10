package com.example.myapplication.ui.screens.settings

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*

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
    viewModel: SettingsViewModel = viewModel()
) {
    var isDarkMode by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userName  = uiState.fullName.ifBlank { "Người dùng" }
    val userEmail = uiState.email
    val userJob   = "Thành viên"

    // Navigate to login after logout
    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) onLogout()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Profile header ────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Primary, PrimaryLight)))
                .padding(horizontal = 20.dp)
                .padding(top = 52.dp, bottom = 32.dp)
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
                        text = userName.first().toString(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = Color.White,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
                    )
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f))
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = userJob,
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Account section ───────────────────────────────────────────────────
        SettingsGroup(title = "Tài khoản") {
            SettingsItem(
                icon = Icons.Outlined.Person,
                label = "Chỉnh sửa hồ sơ",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Outlined.Lock,
                label = "Đổi mật khẩu",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Outlined.AccountBalance,
                label = "Tài khoản ngân hàng",
                subtitle = "Chưa liên kết",
                onClick = {}
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── Preferences ────────────────────────────────────────────────────────
        SettingsGroup(title = "Tuỳ chỉnh") {
            SettingsToggleItem(
                icon = Icons.Outlined.DarkMode,
                label = "Chế độ tối",
                checked = isDarkMode,
                onCheckedChange = { isDarkMode = it }
            )
            SettingsToggleItem(
                icon = Icons.Outlined.Notifications,
                label = "Thông báo",
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
            SettingsItem(
                icon = Icons.Outlined.Language,
                label = "Ngôn ngữ",
                subtitle = "Tiếng Việt",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Outlined.CurrencyExchange,
                label = "Đơn vị tiền tệ",
                subtitle = "VND (₫)",
                onClick = {}
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── About ─────────────────────────────────────────────────────────────
        SettingsGroup(title = "Về ứng dụng") {
            SettingsItem(
                icon = Icons.Outlined.Info,
                label = "Phiên bản",
                subtitle = "1.0.0",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Outlined.PrivacyTip,
                label = "Chính sách bảo mật",
                onClick = {}
            )
            SettingsItem(
                icon = Icons.Outlined.Help,
                label = "Trợ giúp & Phản hồi",
                onClick = {}
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── Logout ────────────────────────────────────────────────────────────
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            OutlineButton(
                text = "🚪 Đăng xuất",
                onClick = { showLogoutDialog = true },
                color = Expense
            )
        }

        Spacer(Modifier.height(32.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(Icons.Default.Logout, contentDescription = null, tint = Expense, modifier = Modifier.size(32.dp))
            },
            title = { Text("Đăng xuất?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Bạn có chắc muốn đăng xuất không?", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)) },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; viewModel.logout() }) {
                    Text("Đăng xuất", color = Expense, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Huỷ") }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = Surface
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(content = content)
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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = label, style = MaterialTheme.typography.bodyMedium)
                if (subtitle.isNotEmpty()) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
    Divider(color = BorderLight, modifier = Modifier.padding(start = 66.dp))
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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
            }
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Primary
            )
        )
    }
    Divider(color = BorderLight, modifier = Modifier.padding(start = 66.dp))
}