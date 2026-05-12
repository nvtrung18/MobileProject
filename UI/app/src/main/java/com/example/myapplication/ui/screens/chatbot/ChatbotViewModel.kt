package com.example.myapplication.ui.screens.chatbot

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.TransactionRequest
import com.example.myapplication.ui.components.defaultCategories
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class ChatbotViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = AppDependencies.aiRepository
    private val txRepo = AppDependencies.transactionRepository
    private val categoryRepo = AppDependencies.categoryRepository

    private val _messages = MutableStateFlow(listOf(welcomeMessage))
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    private var lastSuggestion: TransactionSuggestion? = null

    fun send(text: String) {
        if (text.isBlank()) return

        // 1. Thêm tin nhắn của người dùng
        val userMsg = ChatMessage(
            id      = UUID.randomUUID().toString(),
            content = text,
            type    = MessageType.USER
        )
        _messages.value = _messages.value + userMsg
        _isTyping.value = true

        viewModelScope.launch {
            // 2. Nhận diện ý định thêm giao dịch (Heuristic)
            // Tìm số tiền (ví dụ: 50k, 50000, 50.000)
            val amountRegex = Regex("""(\d+)\s*(k|K|000|đ|d)?""")
            val match = amountRegex.find(text)
            
            val isTransactionIntent = text.contains("ăn", ignoreCase = true) || 
                                     text.contains("mua", ignoreCase = true) || 
                                     text.contains("chi", ignoreCase = true) ||
                                     text.contains("trả", ignoreCase = true) ||
                                     match != null

            // 3. Gọi AI để lấy câu trả lời văn bản
            val result = aiRepo.chat(text)
            _isTyping.value = false

            result.fold(
                onSuccess = { response ->
                    if (isTransactionIntent && match != null) {
                        // Trích xuất số tiền
                        var amount = match.groupValues[1].toLongOrNull() ?: 0
                        val unit = match.groupValues.getOrNull(2)?.lowercase()
                        if (unit == "k") amount *= 1000
                        if (amount > 0 && amount < 1000) amount *= 1000 // Tự hiểu 50 -> 50.000
                        
                        // 4. Xác định danh mục dựa trên từ khóa (FE logic)
                        val categoryKeywords = mapOf(
                            "Ăn uống" to listOf("ăn", "uống", "cafe", "phở", "cơm", "bánh", "nước", "snack"),
                            "Đi lại" to listOf("xe", "taxi", "grab", "bus", "xăng", "vé", "di chuyển", "tàu"),
                            "Mua sắm" to listOf("mua", "áo", "quần", "giày", "siêu thị", "shopee", "tiki", "lazada"),
                            "Y tế" to listOf("thuốc", "bệnh", "khám", "y tế", "vitamin"),
                            "Giải trí" to listOf("phim", "game", "du lịch", "chơi", "hát", "karaoke"),
                            "Điện nước" to listOf("điện", "nước", "internet", "wifi", "cước", "truyền hình")
                        )

                        val detectedCategoryName = categoryKeywords.entries.find { entry ->
                            entry.value.any { keyword -> text.contains(keyword, ignoreCase = true) }
                        }?.key ?: "Khác"

                        val suggestion = TransactionSuggestion(
                            category = defaultCategories.find { it.name.contains(detectedCategoryName, true) } ?: defaultCategories.last(),
                            amount = amount,
                            note = text
                        )
                        lastSuggestion = suggestion
                        
                        // Hiển thị cả câu trả lời của AI và Thẻ đề xuất
                        val botMsg = ChatMessage(
                            id      = UUID.randomUUID().toString(),
                            content = response.reply,
                            type    = MessageType.TRANSACTION_SUGGESTION,
                            transactionSuggestion = suggestion
                        )
                        _messages.value = _messages.value + botMsg
                    } else {
                        // Chỉ hiển thị tin nhắn văn bản bình thường
                        val botMsg = ChatMessage(
                            id      = UUID.randomUUID().toString(),
                            content = response.reply,
                            type    = MessageType.BOT
                        )
                        _messages.value = _messages.value + botMsg
                    }
                },
                onFailure = {
                    val botMsg = ChatMessage(
                        id      = UUID.randomUUID().toString(),
                        content = "⚠️ Không thể kết nối đến AI. Vui lòng kiểm tra mạng.",
                        type    = MessageType.BOT
                    )
                    _messages.value = _messages.value + botMsg
                }
            )
        }
    }

    /** Gọi API lưu giao dịch thật khi người dùng bấm xác nhận trên thẻ */
    fun confirmSuggestion() {
        val suggestion = lastSuggestion ?: return
        
        viewModelScope.launch {
            // Thử tìm Category ID thật từ server để đồng bộ với Ngân sách
            var categoryId: Long? = null
            categoryRepo.list().onSuccess { cats ->
                categoryId = cats.find { it.name.contains(suggestion.category.name, true) }?.id
            }

            val request = TransactionRequest(
                amount = suggestion.amount.toDouble(),
                type = "EXPENSE",
                transactionDate = LocalDate.now().toString(),
                categoryId = categoryId,
                note = suggestion.note
            )

            txRepo.create(request).fold(
                onSuccess = {
                    _messages.value = _messages.value + ChatMessage(
                        id      = UUID.randomUUID().toString(),
                        content = "✅ Đã lưu chi tiêu: ${suggestion.category.name} -${suggestion.amount}đ thành công!",
                        type    = MessageType.BOT
                    )
                    lastSuggestion = null
                },
                onFailure = {
                    _messages.value = _messages.value + ChatMessage(
                        id      = UUID.randomUUID().toString(),
                        content = "❌ Lỗi khi lưu: ${it.message}",
                        type    = MessageType.BOT
                    )
                }
            )
        }
    }

    fun dismissSuggestion() {
        lastSuggestion = null
        // Có thể xóa tin nhắn đề xuất cuối cùng nếu muốn
    }

    fun clearHistory() {
        _messages.value = listOf(welcomeMessage)
    }
}
