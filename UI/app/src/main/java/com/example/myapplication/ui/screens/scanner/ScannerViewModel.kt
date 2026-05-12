package com.example.myapplication.ui.screens.scanner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.ParseReceiptResponse
import com.example.myapplication.data.repository.TransactionRepository
import com.example.myapplication.data.network.model.TransactionRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed class ScannerUiState {
    object Idle    : ScannerUiState()
    object Parsing : ScannerUiState()
    data class Result(val data: ParseReceiptResponse) : ScannerUiState()
    object Saving  : ScannerUiState()
    object Saved   : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = AppDependencies.aiRepository
    private val txRepo = AppDependencies.transactionRepository

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState = _uiState.asStateFlow()

    /** Called from Android with the raw OCR text from ML Kit */
    fun parseOcrText(ocrText: String) {
        if (ocrText.isBlank()) {
            _uiState.value = ScannerUiState.Error("Không nhận diện được văn bản từ ảnh")
            return
        }
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Parsing
            aiRepo.parseReceipt(ocrText).fold(
                onSuccess = { _uiState.value = ScannerUiState.Result(it) },
                onFailure = { _uiState.value = ScannerUiState.Error(it.message ?: "Lỗi phân tích") }
            )
        }
    }

    /** Save the parsed result as a real transaction */
    fun saveTransaction(result: ParseReceiptResponse) {
        val amount = result.amount
        if (amount == null) {
            _uiState.value = ScannerUiState.Error("Không tìm thấy số tiền trên hóa đơn. Vui lòng kiểm tra lại ảnh.")
            return
        }

        viewModelScope.launch {
            _uiState.value = ScannerUiState.Saving

            // 1. Normalize type for Backend (must be exactly "EXPENSE" or "INCOME")
            // AI might return "expense", "Chi tiêu", etc.
            val normalizedType = if (result.type.uppercase().contains("INCOME") || result.type.contains("Thu nhập")) {
                "INCOME"
            } else {
                "EXPENSE"
            }

            // 2. Try to find a matching category ID so it shows up in Budgets
            var categoryId: Long? = null
            val categoriesResult = AppDependencies.categoryRepository.list()
            if (categoriesResult.isSuccess) {
                val categories = categoriesResult.getOrNull() ?: emptyList()
                // Try to match categoryHint from AI with our categories
                val matchedCategory = categories.find { 
                    it.name.equals(result.categoryHint, ignoreCase = true) ||
                    (result.categoryHint?.contains(it.name, ignoreCase = true) == true)
                }
                // Fallback: If no match, pick the first Expense category so it's not null
                categoryId = matchedCategory?.id ?: categories.find { it.type == "EXPENSE" }?.id
            }

            val request = TransactionRequest(
                amount          = amount,
                type            = normalizedType,
                transactionDate = result.date ?: LocalDate.now().toString(),
                categoryId      = categoryId,
                note            = result.note ?: "Quét từ hóa đơn AI"
            )

            txRepo.create(request).fold(
                onSuccess = { _uiState.value = ScannerUiState.Saved },
                onFailure = { _uiState.value = ScannerUiState.Error(it.message ?: "Lỗi lưu giao dịch") }
            )
        }
    }

    fun reset() { _uiState.value = ScannerUiState.Idle }
}
