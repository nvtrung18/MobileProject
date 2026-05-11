package com.example.myapplication.ui.screens.dashboard

import android.app.Application
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.CategoryEntity
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.data.repository.TransactionRepository
import com.example.myapplication.ui.components.defaultCategories
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    
    val allTransactions: StateFlow<List<TransactionEntity>>
    val allCategories: StateFlow<List<CategoryEntity>>

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)

        allTransactions = repository.getAllTransactions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
            
        allCategories = repository.getAllCategories()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Seed data if empty
        viewModelScope.launch {
            val currentCats = repository.getAllCategories().first()
            if (currentCats.isEmpty()) {
                val entities = defaultCategories.map {
                    CategoryEntity(
                        id = it.id,
                        name = it.name,
                        emoji = it.emoji,
                        colorValue = it.color.value.toLong(),
                        isExpense = it.isExpense
                    )
                }
                repository.seedCategories(entities)
            }
        }
    }

    fun addSampleTransaction() {
        viewModelScope.launch {
            _isLoading.value = true
            val sample = TransactionEntity(
                amount = 50000,
                note = "Giao dịch mẫu",
                categoryId = "1",
                dateMillis = System.currentTimeMillis(),
                isExpense = true
            )
            repository.addTransaction(sample)
            _isLoading.value = false
        }
    }
}
