package com.example.myapplication.ui.screens.notification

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
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/notification/NotificationScreen.kt
 *
 * Màn hình thông báo.
 * API: GET /api/Notifications/GetAll | PUT /api/Notifications/read | DELETE /api/Notifications/Delete
 */

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val emoji: String,
    val time: String,
    val isRead: Boolean,
    val type: String // "transaction" | "budget" | "saving" | "system"
)

val mockNotifications = listOf(
    NotificationItem("1", "Giao dịch mới", "Bạn đã chi 120,000đ cho Ăn uống", "🍜", "Vừa xong", false, "transaction"),
    NotificationItem("2", "Cảnh báo ngân sách", "Ngân sách Nhà ở đã dùng 60%", "⚠️", "5 phút trước", false, "budget"),
    NotificationItem("3", "Mục tiêu tiết kiệm", "Bạn đã đạt 40% mục tiêu 'Học khóa lập trình'", "🎯", "1 giờ trước", true, "saving"),
    NotificationItem("4", "Giao dịch mới", "Đã nhận 5,000,000đ - Lương tháng 1", "💰", "Hôm qua", true, "transaction"),
    NotificationItem("5", "Nhắc nhở", "Bạn chưa nhập chi tiêu hôm nay", "📝", "Hôm qua", true, "system"),
)

@Composable
fun NotificationScreen(onBack: () -> Unit = {}) {
    var notifications by remember { mutableStateOf(mockNotifications) }
    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Thông báo".tr,
                onBackClick = onBack,
                actions = {
                    if (unreadCount > 0) {
                        TextButton(onClick = {
                            notifications = notifications.map { it.copy(isRead = true) }
                        }) {
                            Text("Đọc tất cả".tr, color = Primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    emoji = "🔔",
                    title = "Không có thông báo".tr,
                    subtitle = "Bạn đã đọc tất cả thông báo".tr
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Unread section
                val unread = notifications.filter { !it.isRead }
                if (unread.isNotEmpty()) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Chưa đọc".tr, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Primary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$unreadCount",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                )
                            }
                        }
                    }
                    items(unread) { notif ->
                        NotificationCard(
                            notification = notif,
                            onClick = {
                                notifications = notifications.map {
                                    if (it.id == notif.id) it.copy(isRead = true) else it
                                }
                            },
                            onDelete = {
                                notifications = notifications.filter { it.id != notif.id }
                            }
                        )
                    }
                }

                // Read section
                val read = notifications.filter { it.isRead }
                if (read.isNotEmpty()) {
                    item {
                        Text("Đã đọc".tr,
                            style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(read) { notif ->
                        NotificationCard(
                            notification = notif,
                            onClick = {},
                            onDelete = {
                                notifications = notifications.filter { it.id != notif.id }
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationCard(
    notification: NotificationItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ExpenseLight)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Expense)
            }
        },
        enableDismissFromStartToEnd = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (!notification.isRead) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Notification icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        when (notification.type) {
                            "transaction" -> Primary.copy(alpha = 0.1f)
                            "budget" -> Warning.copy(alpha = 0.15f)
                            "saving" -> Income.copy(alpha = 0.1f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = notification.emoji, fontSize = 20.sp)
            }

            // Content
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (!notification.isRead) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Primary)
                        )
                    }
                }
                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
                Text(
                    text = notification.time,
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                )
            }
        }
    }
}