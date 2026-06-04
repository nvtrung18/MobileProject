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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.network.model.NotificationResponse
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Composable
fun NotificationScreen(
    onBack: () -> Unit = {},
    viewModel: NotificationViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notifications = uiState.notifications
    val unreadCount   = notifications.count { !it.readStatus }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Thông báo",
                onBackClick = onBack,
                actions = {
                    if (unreadCount > 0) {
                        TextButton(onClick = {
                            notifications.filter { !it.readStatus }
                                .forEach { viewModel.markRead(it.id) }
                        }) {
                            Text("Đọc tất cả", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(icon = Icons.Default.Notifications, title = "Không có thông báo", subtitle = "Bạn đã đọc tất cả thông báo")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val unread = notifications.filter { !it.readStatus }
                if (unread.isNotEmpty()) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Chưa đọc", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Box(
                                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("$unreadCount", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onPrimary))
                            }
                        }
                    }
                    items(unread, key = { it.id }) { notif ->
                        NotificationCard(notification = notif, onClick = { viewModel.markRead(notif.id) })
                    }
                }

                val read = notifications.filter { it.readStatus }
                if (read.isNotEmpty()) {
                    item {
                        Text("Đã đọc", style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), modifier = Modifier.padding(top = 8.dp))
                    }
                    items(read, key = { it.id }) { notif ->
                        NotificationCard(notification = notif, onClick = {})
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun NotificationCard(notification: NotificationResponse, onClick: () -> Unit) {
    val typeIcon = when (notification.type) {
        "BUDGET"      -> Icons.Default.Warning
        "GOAL"        -> Icons.Default.TrackChanges
        "TRANSACTION" -> Icons.Default.SwapHoriz
        else          -> Icons.Default.Notifications
    }
    val timeFormatted = try {
        val dt = OffsetDateTime.parse(notification.createdAt)
        dt.format(DateTimeFormatter.ofPattern("HH:mm dd/MM"))
    } catch (_: Exception) { notification.createdAt }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (!notification.readStatus) MaterialTheme.colorScheme.primaryContainer.copy(0.4f) else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                .background(when (notification.type) {
                    "TRANSACTION" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    "BUDGET"      -> Warning.copy(alpha = 0.15f)
                    "GOAL"        -> Income.copy(alpha = 0.1f)
                    else          -> MaterialTheme.colorScheme.surfaceVariant
                }),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = typeIcon,
                contentDescription = null,
                tint = when (notification.type) {
                    "TRANSACTION" -> MaterialTheme.colorScheme.primary
                    "BUDGET"      -> Warning
                    "GOAL"        -> Income
                    else          -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (!notification.readStatus) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )
                if (!notification.readStatus) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                }
            }
            Text(text = notification.message, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), maxLines = 2)
            Text(text = timeFormatted, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f)))
        }
    }
}