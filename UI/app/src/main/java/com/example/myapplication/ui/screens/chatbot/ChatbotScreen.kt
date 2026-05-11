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
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme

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
    val note: String
)

val welcomeMessage = ChatMessage(
    id = "welcome",
    content = "Xin chào! 👋 Mình là AI hỗ trợ tài chính của bạn. Mình có thể giúp bạn:\n• Xem thống kê chi tiêu\n• Thêm giao dịch nhanh\n• Tư vấn tài chính\n• Hướng dẫn sử dụng app",
    type = MessageType.BOT
)

@Composable
fun ChatbotScreen(onBack: () -> Unit = {}) {
    var inputText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(listOf(welcomeMessage)) }
    val listState = rememberLazyListState()

    // Quick prompts
    val quickPrompts = listOf(
        "Hôm nay tôi chi bao nhiêu?",
        "Ăn trưa 50k",
        "Tháng này tiết kiệm được bao nhiêu?",
        "Gợi ý cắt giảm chi tiêu"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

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
                                text = "Bạn có thể hỏi mình:".tr,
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
                            BotBubble(message = msg)
                            TransactionSuggestionCard(
                                suggestion = suggestion,
                                onConfirm = {
                                    // TODO: POST /api/Transactions/Create
                                    messages = messages + ChatMessage(
                                        id = System.currentTimeMillis().toString(),
                                        content = "✅ Đã thêm giao dịch thành công!",
                                        type = MessageType.BOT
                                    )
                                },
                                onCancel = {
                                    messages = messages.dropLast(1)
                                }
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
                    if (inputText.isNotEmpty()) {
                        val userMsg = ChatMessage(
                            id = System.currentTimeMillis().toString(),
                            content = inputText,
                            type = MessageType.USER
                        )
                        messages = messages + userMsg
                        val query = inputText
                        inputText = ""
                        isTyping = true

                        // Simulate bot response
                        // TODO: thay bằng POST /api/Chatbot/extract
                        isTyping = false
                        val botResponse = generateMockResponse(query)
                        messages = messages + botResponse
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
            id = System.currentTimeMillis().toString(),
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
            id = System.currentTimeMillis().toString(),
            content = "📊 **Tháng này bạn đã chi tiêu:**\n• Ăn uống: 500,000đ\n• Đi lại: 200,000đ\n• Mua sắm: 300,000đ\n\n**Tổng chi: 1,000,000đ**\n\nBạn đang chi tiêu hợp lý 👍",
            type = MessageType.BOT
        )
    } else {
        ChatMessage(
            id = System.currentTimeMillis().toString(),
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
                        .background(Brush.linearGradient(listOf(Primary, PrimaryLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤖", fontSize = 20.sp)
                }
                Column {
                    Text("AI Hỗ trợ".tr, style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Income))
                        Text("Đang hoạt động".tr, style = MaterialTheme.typography.labelSmall.copy(color = Income))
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
                    .background(Primary)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                )
            }
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall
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
                .background(Brush.linearGradient(listOf(Primary, PrimaryLight))),
            contentAlignment = Alignment.Center
        ) {
            Text("🤖", fontSize = 16.sp)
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
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun TransactionSuggestionCard(
    suggestion: TransactionSuggestion,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Spacer(Modifier.width(40.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Spacer(Modifier.width(40.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.dp, Primary.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Giao dịch được đề xuất".tr,
                    style = MaterialTheme.typography.titleSmall.copy(color = Primary)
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
                        Text(text = suggestion.category.emoji, fontSize = 20.sp)
                    }
                    Column {
                        Text(suggestion.category.name, style = MaterialTheme.typography.titleSmall)
                        Text(suggestion.note, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "-${formatCurrencyFull(suggestion.amount)}",
                        style = MaterialTheme.typography.titleSmall.copy(color = Expense, fontWeight = FontWeight.Bold)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text("Thêm giao dịch".tr, style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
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
                .background(Brush.linearGradient(listOf(Primary, PrimaryLight))),
            contentAlignment = Alignment.Center
        ) {
            Text("🤖", fontSize = 16.sp)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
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
                placeholder = { Text("Nhập tin nhắn...".tr, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (text.isNotEmpty()) Primary else MaterialTheme.colorScheme.outlineVariant)
                    .clickable(enabled = text.isNotEmpty(), onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Gửi",
                    tint = Color.White,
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
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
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