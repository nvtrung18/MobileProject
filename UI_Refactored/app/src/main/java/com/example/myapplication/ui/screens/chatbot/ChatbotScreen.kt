package com.example.myapplication.ui.screens.chatbot

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import java.util.UUID

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/chatbot/ChatbotScreen.kt
 *
 * Màn hình AI chatbot hỗ trợ chi tiêu.
 * Hỗ trợ: hỏi đáp tài chính, thêm giao dịch nhanh, hướng dẫn app
 * API: POST /api/Chatbot/extract
 */

enum class MessageType { USER, BOT, TRANSACTION_SUGGESTION }

data class ChatMessage(
    val id: String,
    val content: String,
    val type: MessageType,
    val transactionSuggestion: TransactionSuggestion? = null,
    val timestamp: String = "Vừa xong"
)

data class TransactionSuggestion(
    val category: CategoryInfo,
    val amount: Long,
    val type: String = "EXPENSE",
    val note: String
)

val welcomeMessage = ChatMessage(
    id = "welcome",
    content = "Xin chào! 👋 Mình là AI hỗ trợ tài chính của bạn. Mình có thể giúp bạn:\n• Xem thống kê chi tiêu\n• Thêm giao dịch nhanh\n• Tư vấn tài chính\n• Hướng dẫn sử dụng app",
    type = MessageType.BOT
)

@Composable
fun ChatbotScreen(
    onBack: () -> Unit = {},
    viewModel: ChatbotViewModel = viewModel()
) {
    var inputText by remember { mutableStateOf("") }
    val messages  by viewModel.messages.collectAsStateWithLifecycle()
    val isTyping  by viewModel.isTyping.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "Hôm nay tôi chi bao nhiêu?",
        "Ăn trưa 50k",
        "Tháng này tiết kiệm được bao nhiêu?",
        "Gợi ý cắt giảm chi tiêu"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    
    val settingsStore = remember { com.example.myapplication.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Scaffold(
        topBar = {
            ChatTopBar(onBack = onBack)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Messages ──────────────────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick prompt chips (only show when no messages besides welcome)
                if (messages.size == 1) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Bạn có thể hỏi mình:",
                                style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            quickPrompts.chunked(2).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { prompt ->
                                        QuickPromptChip(
                                            text = prompt,
                                            onClick = {
                                                inputText = prompt
                                                // trigger send
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    when (msg.type) {
                        MessageType.USER -> UserBubble(message = msg)
                        MessageType.BOT -> BotBubble(message = msg)
                        MessageType.TRANSACTION_SUGGESTION -> msg.transactionSuggestion?.let { suggestion ->
                            TransactionSuggestionCard(
                                suggestion = suggestion,
                                currency = currency,
                                onConfirm = { viewModel.confirmSuggestion(suggestion, msg.id) },
                                onCancel  = { viewModel.dismissSuggestion(msg.id) }
                            )
                        }
                    }
                }

                if (isTyping) {
                    item { TypingIndicator() }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }

            // ── Input ─────────────────────────────────────────────────────────
            ChatInputBar(
                text = inputText,
                onTextChange = { inputText = it },
                onSend = {
                    val msg = inputText.trim()
                    if (msg.isNotEmpty()) {
                        viewModel.send(msg)
                        inputText = ""
                    }
                }
            )
        }
    }
}

private fun generateMockResponse(query: String): ChatMessage {
    // Detect add transaction intent
    val amountRegex = Regex("""(\d+)k?""")
    val match = amountRegex.find(query)

    return if (query.contains("ăn") || query.contains("mua") || query.contains("chi") || query.contains("k")) {
        val amount = (match?.groupValues?.get(1)?.toLongOrNull() ?: 50) *
                if (query.contains("k")) 1_000 else 1
        ChatMessage(
            id = UUID.randomUUID().toString(),
            content = "Giao dịch được đề xuất",
            type = MessageType.TRANSACTION_SUGGESTION,
            transactionSuggestion = TransactionSuggestion(
                category = defaultCategories[0],
                amount = if (amount < 1000) amount * 1000 else amount,
                note = query
            )
        )
    } else if (query.contains("tháng") || query.contains("hôm nay") || query.contains("chi tiêu")) {
        ChatMessage(
            id = UUID.randomUUID().toString(),
            content = "📊 **Tháng này bạn đã chi tiêu:**\n• Ăn uống: 500,000đ\n• Đi lại: 200,000đ\n• Mua sắm: 300,000đ\n\n**Tổng chi: 1,000,000đ**\n\nBạn đang chi tiêu hợp lý 👍",
            type = MessageType.BOT
        )
    } else {
        ChatMessage(
            id = UUID.randomUUID().toString(),
            content = "Mình chưa hiểu yêu cầu của bạn. Bạn có thể thử:\n• 'Ăn trưa 50k'\n• 'Tháng này tôi chi bao nhiêu?'\n• 'Gợi ý tiết kiệm'",
            type = MessageType.BOT
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text("AI Hỗ trợ", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Income))
                        Text("Đang hoạt động", style = MaterialTheme.typography.labelSmall.copy(color = Income))
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Đóng", tint = MaterialTheme.colorScheme.onSurface)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun UserBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onPrimary)
                )
            }
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
private fun BotBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                )
            }
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
private fun TransactionSuggestionCard(
    suggestion: TransactionSuggestion,
    currency: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Spacer(Modifier.width(40.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Spacer(Modifier.width(40.dp))
        val isIncome = suggestion.type.equals("INCOME", ignoreCase = true)
        val amountColor = if (isIncome) Income else Expense
        val amountPrefix = if (isIncome) "+" else "-"
        Card(
            modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Giao dịch được đề xuất",
                    style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.primary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(suggestion.category.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIconForName(suggestion.category.name),
                            contentDescription = null,
                            tint = suggestion.category.color,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(suggestion.category.name, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurface))
                        Text(suggestion.note, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "$amountPrefix${formatAmountFull(suggestion.amount, currency)}",
                        style = MaterialTheme.typography.titleSmall.copy(color = amountColor, fontWeight = FontWeight.Bold)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text("Thêm giao dịch", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onPrimary))
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)))
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Nhập tin nhắn...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (text.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    .clickable(enabled = text.isNotEmpty(), onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Gửi",
                    tint = if (text.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickPromptChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            maxLines = 2
        )
    }
}
