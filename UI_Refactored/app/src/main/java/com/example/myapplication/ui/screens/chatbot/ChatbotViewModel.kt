package com.example.myapplication.ui.screens.chatbot

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ai.chatbot.LlmProcessor
import com.example.myapplication.ai.models.TransactionExtracted
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.TransactionRequest
import com.example.myapplication.utils.CategoryMapper
import com.example.myapplication.utils.VietnameseFinanceParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.time.LocalDate
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class ChatbotViewModel(application: Application) : AndroidViewModel(application) {

    private val txRepo = AppDependencies.transactionRepository
    private val categoryRepo = AppDependencies.categoryRepository
    private val llmProcessor = LlmProcessor()


    private val _messages = MutableStateFlow(listOf(welcomeMessage))
    val messages = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping = _isTyping.asStateFlow()

    fun send(text: String) {
        if (text.isBlank()) return

        _messages.value = _messages.value + ChatMessage(
            id = UUID.randomUUID().toString(),
            content = text,
            type = MessageType.USER
        )
        _isTyping.value = true

        viewModelScope.launch {
            if (!isFinanceScope(text)) {
                _isTyping.value = false
                _messages.value = _messages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    content = "Mình chỉ hỗ trợ các nội dung liên quan đến chi tiêu, thu nhập, ngân sách, tiết kiệm và cách dùng app quản lý tài chính. Bạn hãy hỏi mình về các khoản thu/chi hoặc nhập giao dịch cần ghi lại nhé.",
                    type = MessageType.BOT
                )
                return@launch
            }

            val aiExtractedList = extractTransactions(text).filter { it.amount > 0 }
            val extractedList = if (aiExtractedList.isNotEmpty()) {
                aiExtractedList
            } else {
                val local = localFallbackExtract(text)
                listOfNotNull(local?.takeIf { it.amount > 0 })
            }
            
            _isTyping.value = false

            val suggestions = extractedList.map { it.toSuggestion(text) }

            if (suggestions.isEmpty()) {
                _messages.value = _messages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    content = buildLocalReply(text, emptyList()),
                    type = MessageType.BOT
                )
            } else {
                val botMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    content = buildLocalReply(text, suggestions),
                    type = MessageType.BOT
                )
                
                val suggestionMessages = suggestions.map {
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        content = "",
                        type = MessageType.TRANSACTION_SUGGESTION,
                        transactionSuggestion = it
                    )
                }
                
                _messages.value = _messages.value + botMessage + suggestionMessages
            }
        }
    }

    fun confirmSuggestion(suggestion: TransactionSuggestion, messageId: String) {
        viewModelScope.launch {
            var categoryId: Long? = null
            categoryRepo.list().onSuccess { cats ->
                categoryId = CategoryMapper.findApiCategory(
                    categories = cats,
                    requestedName = suggestion.category.name,
                    note = suggestion.note,
                    type = suggestion.type
                )?.id
            }

            val request = TransactionRequest(
                amount = suggestion.amount.toDouble(),
                type = suggestion.type,
                transactionDate = LocalDate.now().toString(),
                categoryId = categoryId,
                note = suggestion.note
            )

            txRepo.create(request).fold(
                onSuccess = {
                    val prefix = if (suggestion.type == "INCOME") "+" else "-"
                    _messages.value = _messages.value.map {
                        if (it.id == messageId) {
                            it.copy(
                                type = MessageType.BOT,
                                content = "Đã lưu giao dịch: ${suggestion.category.name} $prefix${suggestion.amount}đ thành công!",
                                transactionSuggestion = null
                            )
                        } else it
                    }
                },
                onFailure = {
                    _messages.value = _messages.value + ChatMessage(
                        id = UUID.randomUUID().toString(),
                        content = "Lỗi khi lưu: ${it.message}",
                        type = MessageType.BOT
                    )
                }
            )
        }
    }

    fun dismissSuggestion(messageId: String) {
        _messages.value = _messages.value.filter { it.id != messageId }
    }

    fun clearHistory() {
        _messages.value = listOf(welcomeMessage)
    }

    private suspend fun extractTransactions(text: String): List<TransactionExtracted> =
        suspendCoroutine { continuation ->
            llmProcessor.processTextToJson(text, object : LlmProcessor.LlmCallback {
                override fun onSuccess(transactions: List<TransactionExtracted>) {
                    continuation.resume(transactions)
                }

                override fun onError(error: String?) {
                    continuation.resume(emptyList())
                }
            })
        }

    private fun TransactionExtracted.toSuggestion(originalText: String): TransactionSuggestion {
        val normalizedType = normalizeType(type, originalText)
        val categoryName = category?.takeIf { it.isNotBlank() } ?: detectCategoryName(VietnameseFinanceParser.normalize(originalText), normalizedType)
        return TransactionSuggestion(
            category = CategoryMapper.findDisplayCategory(categoryName, originalText, normalizedType),
            amount = amount,
            type = normalizedType,
            note = note?.takeIf { it.isNotBlank() } ?: originalText
        )
    }

    private fun localFallbackExtract(text: String): TransactionExtracted? {
        val amount = VietnameseFinanceParser.parseAmount(text) ?: return null
        val normalizedText = VietnameseFinanceParser.normalize(text)
        val type = normalizeType(null, normalizedText)
        return TransactionExtracted(
            amount = amount,
            type = type,
            category = detectCategoryName(normalizedText, type),
            note = text
        )
    }

    private fun isFinanceScope(text: String): Boolean {
        return VietnameseFinanceParser.isFinanceScope(text)
    }

    private fun buildLocalReply(text: String, suggestions: List<TransactionSuggestion>): String {
        if (suggestions.isNotEmpty()) {
            return "Mình đã nhận diện được ${suggestions.size} giao dịch và đề xuất ghi nhận bên dưới:"
        }

        val normalized = VietnameseFinanceParser.normalize(text)
        return when {
            listOf("huong dan", "cach dung", "su dung").any { normalized.contains(it) } ->
                "Bạn có thể nhập nhanh như: 'ăn sáng 50k', 'nhận lương 10m', hoặc dùng quét hóa đơn để tạo giao dịch từ ảnh."
            listOf("thong ke", "bao nhieu", "so du", "tong chi").any { normalized.contains(it) } ->
                "Phần thống kê chi tiết nằm ở màn báo cáo và dashboard. Chatbot hiện tập trung nhận diện nhanh giao dịch thu/chi từ tin nhắn."
            else ->
                "Mình chưa tìm thấy giao dịch trong tin nhắn này. Bạn thử nhập kèm số tiền, ví dụ: 'ăn trưa 50k' hoặc 'nhận lương 10m'."
        }
    }

    private fun normalizeType(rawType: String?, text: String): String {
        val normalized = VietnameseFinanceParser.normalize("$rawType $text")
        val incomeKeywords = listOf(
            "income", "thu nhap", "nhan luong", "luong", "tien luong", "thuong",
            "bonus", "duoc chuyen", "ban duoc", "nhan tien", "tien ve", "hoan tien",
            "freelance", "lam them"
        )
        return if (incomeKeywords.any { normalized.contains(it) }) "INCOME" else "EXPENSE"
    }

    private fun detectCategoryName(normalizedText: String, type: String): String {
        if (type == "INCOME") {
            return if (listOf("luong", "salary").any { normalizedText.contains(it) }) "Lương" else "Khác"
        }

        val categoryKeywords = mapOf(
            "Ăn uống" to listOf("an", "uong", "cafe", "pho", "com", "banh", "nuoc", "snack", "tra sua"),
            "Đi lại" to listOf("xe", "taxi", "grab", "bus", "xang", "ve", "di chuyen", "tau"),
            "Mua sắm" to listOf("mua", "ao", "quan", "giay", "sieu thi", "shopee", "tiki", "lazada", "laptop", "dien thoai", "may tinh"),
            "Y tế" to listOf("thuoc", "benh", "kham", "y te", "vitamin"),
            "Giải trí" to listOf("phim", "game", "du lich", "choi", "hat", "karaoke"),
            "Hóa đơn" to listOf("dien", "nuoc", "internet", "wifi", "cuoc", "truyen hinh", "tien phong", "tien nha", "thue nha", "nha tro", "phong tro", "gas"),
            "Giáo dục" to listOf("hoc", "hoc phi", "sach", "khoa hoc")
        )

        return categoryKeywords.entries.find { entry ->
            entry.value.any { keyword -> normalizedText.contains(keyword) }
        }?.key ?: "Khác"
    }

    private fun parseVietnameseAmount(rawText: String): Long? {
        val text = normalizeVietnamese(rawText).replace(',', '.')
        val numberWithUnit = Regex(
            """(?<!\w)(\d+(?:[.]\d+)?)\s*(trieu|tr|m|cu|nghin|ngan|k|lit|liet|loet|l|xi)\b""",
            RegexOption.IGNORE_CASE
        ).find(text)

        if (numberWithUnit != null) {
            val value = numberWithUnit.groupValues[1].toDoubleOrNull() ?: return null
            val multiplier = when (numberWithUnit.groupValues[2].lowercase()) {
                "trieu", "tr", "m", "cu" -> 1_000_000.0
                "nghin", "ngan", "k" -> 1_000.0
                "lit", "liet", "loet", "l", "xi" -> 100_000.0
                else -> 1.0
            }
            return (value * multiplier).toLong().takeIf { it > 0 }
        }

        val plainNumber = Regex("""(?<!\w)(\d{1,3}(?:[.]\d{3})+|\d+)(?:\s*d)?\b""")
            .find(text)
            ?.groupValues
            ?.getOrNull(1)
            ?: return null

        return if (plainNumber.contains('.')) {
            plainNumber.replace(".", "").toLongOrNull()
        } else {
            plainNumber.toLongOrNull()?.let { if (it in 1..999) it * 1000 else it }
        }?.takeIf { it > 0 }
    }

    private fun normalizeVietnamese(value: String): String =
        Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('đ', 'd')
}
