package com.example.myapplication.ui.screens.chatbot

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ChatbotViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = AppDependencies.aiRepository

    private val _messages = MutableStateFlow(listOf(welcomeMessage))
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    fun send(text: String) {
        if (text.isBlank()) return

        // Add user message
        val userMsg = ChatMessage(
            id      = UUID.randomUUID().toString(),
            content = text,
            type    = MessageType.USER
        )
        _messages.value = _messages.value + userMsg
        _isTyping.value = true

        viewModelScope.launch {
            val result = aiRepo.chat(text)
            _isTyping.value = false

            val botMsg = result.fold(
                onSuccess = { response ->
                    ChatMessage(
                        id      = UUID.randomUUID().toString(),
                        content = response.reply,
                        type    = MessageType.BOT
                    )
                },
                onFailure = {
                    ChatMessage(
                        id      = UUID.randomUUID().toString(),
                        content = "⚠️ Không thể kết nối đến AI. Vui lòng kiểm tra kết nối mạng.",
                        type    = MessageType.BOT
                    )
                }
            )
            _messages.value = _messages.value + botMsg
        }
    }

    fun confirmSuggestion() {
        _messages.value = _messages.value + ChatMessage(
            id      = UUID.randomUUID().toString(),
            content = "✅ Đã thêm giao dịch thành công!",
            type    = MessageType.BOT
        )
    }

    fun dismissSuggestion() {
        _messages.value = _messages.value.dropLast(1)
    }

    fun clearHistory() {
        _messages.value = listOf(welcomeMessage)
    }
}
