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
        val amount = result.amount ?: return
        viewModelScope.launch {
            _uiState.value = ScannerUiState.Saving
            val request = TransactionRequest(
                amount          = amount,
                type            = result.type,
                transactionDate = result.date ?: LocalDate.now().toString(),
                categoryId      = null,  // user can refine in AddEdit screen
                note            = result.note
            )
            txRepo.create(request).fold(
                onSuccess = { _uiState.value = ScannerUiState.Saved },
                onFailure = { _uiState.value = ScannerUiState.Error(it.message ?: "Lỗi lưu giao dịch") }
            )
        }
    }

    fun reset() { _uiState.value = ScannerUiState.Idle }
}
