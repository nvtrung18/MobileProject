package com.example.myapplication.ui.screens.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.CategoryResponse
import com.example.myapplication.data.network.model.TransactionRequest
import com.example.myapplication.data.network.model.TransactionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed class AddEditUiState {
    object Idle    : AddEditUiState()
    object Loading : AddEditUiState()
    object Success : AddEditUiState()
    object Deleted : AddEditUiState()
    data class Error(val message: String) : AddEditUiState()
}

class AddEditTransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val txRepo  = AppDependencies.transactionRepository
    private val catRepo = AppDependencies.categoryRepository

    private val _uiState = MutableStateFlow<AddEditUiState>(AddEditUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _transaction = MutableStateFlow<TransactionResponse?>(null)
    val transaction = _transaction.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryResponse>>(emptyList())
    val categories = _categories.asStateFlow()

    init {
        viewModelScope.launch {
            catRepo.list().onSuccess { _categories.value = it }
        }
    }

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            txRepo.getById(id).onSuccess { _transaction.value = it }
        }
    }

    fun save(
        id: Long?,
        amount: Double,
        type: String,
        date: LocalDate,
        categoryId: Long?,
        note: String
    ) {
        val request = TransactionRequest(
            amount          = amount,
            type            = type,
            transactionDate = date.toString(),
            categoryId      = categoryId,
            note            = note.ifBlank { null }
        )
        viewModelScope.launch {
            _uiState.value = AddEditUiState.Loading
            val result = if (id == null) txRepo.create(request)
                         else txRepo.update(id, request)
            _uiState.value = result.fold(
                onSuccess = { AddEditUiState.Success },
                onFailure = { AddEditUiState.Error(it.message ?: "Lỗi lưu giao dịch") }
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            _uiState.value = AddEditUiState.Loading
            _uiState.value = txRepo.delete(id).fold(
                onSuccess = { AddEditUiState.Deleted },
                onFailure = { AddEditUiState.Error(it.message ?: "Lỗi xóa giao dịch") }
            )
        }
    }

    fun resetState() { _uiState.value = AddEditUiState.Idle }
}
