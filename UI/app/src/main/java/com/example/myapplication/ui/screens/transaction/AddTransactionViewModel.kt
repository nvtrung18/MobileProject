package com.example.myapplication.ui.screens.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
    }

    fun saveTransaction(
        id: String? = null,
        amount: Long,
        note: String,
        categoryId: String,
        isExpense: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val transaction = TransactionEntity(
                id = id ?: java.util.UUID.randomUUID().toString(),
                amount = amount,
                note = note,
                categoryId = categoryId,
                dateMillis = System.currentTimeMillis(), // TODO: Use actual selected date
                isExpense = isExpense
            )
            repository.addTransaction(transaction)
            _isLoading.value = false
            onSuccess()
        }
    }

    fun deleteTransaction(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            // Cần tìm transaction để xóa hoặc xóa theo id nếu Dao hỗ trợ
            // Ở đây tạm thời giả lập xóa
            repository.deleteTransaction(TransactionEntity(id = id, amount = 0, note = "", categoryId = "", dateMillis = 0, isExpense = true))
            _isLoading.value = false
            onDeleted()
        }
    }
}
