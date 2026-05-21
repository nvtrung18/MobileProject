package com.example.myapplication.ui.screens.scanner

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ai.chatbot.LlmProcessor
import com.example.myapplication.ai.models.TransactionExtracted
import com.example.myapplication.ai.ocr.ReceiptScanner
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.ParseReceiptResponse
import com.example.myapplication.data.network.model.TransactionRequest
import com.example.myapplication.utils.CategoryMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed class ScannerUiState {
    object Idle : ScannerUiState()
    object Parsing : ScannerUiState()
    data class Result(val data: ParseReceiptResponse) : ScannerUiState()
    object Saving : ScannerUiState()
    object Saved : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val txRepo = AppDependencies.transactionRepository
    private val receiptScanner = ReceiptScanner()
    private val llmProcessor = LlmProcessor()

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun parseOcrText(ocrText: String) {
        if (ocrText.isBlank()) {
            _uiState.value = ScannerUiState.Error("Không nhận diện được văn bản từ ảnh")
            return
        }

        _uiState.value = ScannerUiState.Parsing
        llmProcessor.processTextToJson(ocrText, object : LlmProcessor.LlmCallback {
            override fun onSuccess(transactions: List<TransactionExtracted>) {
                val parsed = transactions.firstOrNull { it.amount > 0 }
                _uiState.value = if (parsed != null) {
                    ScannerUiState.Result(parsed.toReceiptResponse(ocrText))
                } else {
                    ScannerUiState.Error("Không tìm thấy giao dịch trên hóa đơn. Vui lòng thử ảnh rõ hơn hoặc chụp toàn bộ hóa đơn.")
                }
            }

            override fun onError(error: String?) {
                _uiState.value = ScannerUiState.Error(error ?: "Lỗi phân tích hóa đơn")
            }
        })
    }

    fun parseReceiptImage(bitmap: Bitmap) {
        _uiState.value = ScannerUiState.Parsing
        receiptScanner.extractTextFromImage(bitmap, object : ReceiptScanner.OcrCallback {
            override fun onSuccess(rawText: String?) {
                parseExtractedReceiptText(rawText.orEmpty(), bitmap)
            }

            override fun onError(errorMessage: String?) {
                parseReceiptImageDirectly(bitmap)
            }
        })
    }

    private fun parseExtractedReceiptText(ocrText: String, bitmap: Bitmap) {
        if (ocrText.isBlank()) {
            parseReceiptImageDirectly(bitmap)
            return
        }

        llmProcessor.processTextToJson(ocrText, object : LlmProcessor.LlmCallback {
            override fun onSuccess(transactions: List<TransactionExtracted>) {
                val parsed = transactions.firstOrNull { it.amount > 0 }
                if (parsed != null) {
                    _uiState.value = ScannerUiState.Result(parsed.toReceiptResponse(ocrText))
                } else {
                    parseReceiptImageDirectly(bitmap)
                }
            }

            override fun onError(error: String?) {
                parseReceiptImageDirectly(bitmap)
            }
        })
    }

    private fun parseReceiptImageDirectly(bitmap: Bitmap) {
        llmProcessor.processImageToJson(bitmap, object : LlmProcessor.LlmCallback {
            override fun onSuccess(transactions: List<TransactionExtracted>) {
                val parsed = transactions.firstOrNull { it.amount > 0 }
                _uiState.value = if (parsed != null) {
                    ScannerUiState.Result(parsed.toReceiptResponse(null))
                } else {
                    ScannerUiState.Error("Không tìm thấy giao dịch trên hóa đơn. Vui lòng thử ảnh rõ hơn hoặc chụp toàn bộ hóa đơn.")
                }
            }

            override fun onError(error: String?) {
                _uiState.value = ScannerUiState.Error(error ?: "Lỗi phân tích hóa đơn")
            }
        })
    }

    fun saveTransaction(result: ParseReceiptResponse) {
        val amount = result.amount
        if (amount == null) {
            _uiState.value = ScannerUiState.Error("Không tìm thấy số tiền trên hóa đơn. Vui lòng kiểm tra lại ảnh.")
            return
        }

        viewModelScope.launch {
            _uiState.value = ScannerUiState.Saving

            val normalizedType = if (
                result.type.uppercase().contains("INCOME") ||
                result.type.contains("Thu nhập")
            ) {
                "INCOME"
            } else {
                "EXPENSE"
            }

            var categoryId: Long? = null
            val categoriesResult = AppDependencies.categoryRepository.list()
            if (categoriesResult.isSuccess) {
                val categories = categoriesResult.getOrNull() ?: emptyList()
                categoryId = CategoryMapper.findApiCategory(
                    categories = categories,
                    requestedName = result.categoryHint,
                    note = result.note,
                    type = normalizedType
                )?.id
            }

            val request = TransactionRequest(
                amount = amount,
                type = normalizedType,
                transactionDate = result.date ?: LocalDate.now().toString(),
                categoryId = categoryId,
                note = result.note ?: "Quét từ hóa đơn AI"
            )

            txRepo.create(request).fold(
                onSuccess = { _uiState.value = ScannerUiState.Saved },
                onFailure = { _uiState.value = ScannerUiState.Error(it.message ?: "Lỗi lưu giao dịch") }
            )
        }
    }

    fun reset() {
        _uiState.value = ScannerUiState.Idle
    }

    private fun TransactionExtracted.toReceiptResponse(rawText: String?): ParseReceiptResponse =
        ParseReceiptResponse(
            amount = amount.toDouble(),
            type = type?.uppercase()?.takeIf { it == "INCOME" || it == "EXPENSE" } ?: "EXPENSE",
            categoryHint = category ?: "Khác",
            note = note ?: rawText?.lineSequence()?.firstOrNull()?.take(80) ?: "Quét từ hóa đơn AI",
            date = null,
            confidence = "HIGH"
        )
}
