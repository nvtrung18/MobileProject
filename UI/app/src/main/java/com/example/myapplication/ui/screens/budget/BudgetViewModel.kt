package com.example.myapplication.ui.screens.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.BudgetEntity
import com.example.myapplication.data.local.entity.CategoryEntity
import com.example.myapplication.data.local.entity.TransactionEntity
import com.example.myapplication.ui.components.CategoryInfo
import com.example.myapplication.ui.components.CatOther
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val budgetDao = db.budgetDao()
    private val transactionDao = db.transactionDao()

    val budgets: StateFlow<List<BudgetItem>>

    init {
        // Kết hợp dữ liệu từ 3 nguồn: Budgets, Transactions, và Categories
        budgets = combine(
            budgetDao.getAllBudgets(),
            transactionDao.getAllTransactions(),
            transactionDao.getAllCategories()
        ) { budgetEntities, transactions, categories ->
            budgetEntities.map { b ->
                val categoryEntity = categories.find { it.id == b.categoryId }
                val spent = transactions
                    .filter { it.isExpense && it.categoryId == b.categoryId }
                    .sumOf { it.amount }
                
                BudgetItem(
                    id = b.id,
                    category = CategoryInfo(
                        id = categoryEntity?.id ?: b.categoryId,
                        name = categoryEntity?.name ?: "Khác",
                        emoji = categoryEntity?.emoji ?: "📌",
                        color = categoryEntity?.let { Color(it.colorValue.toULong()) } ?: CatOther,
                        isExpense = true
                    ),
                    initialAmount = b.amount,
                    currentAmount = spent
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun addBudget(categoryId: String, amount: Long) {
        viewModelScope.launch {
            delay(500) // Giả lập delay
            budgetDao.insertBudget(BudgetEntity(categoryId = categoryId, amount = amount))
        }
    }

    fun updateBudget(id: String, categoryId: String, amount: Long) {
        viewModelScope.launch {
            delay(500)
            budgetDao.insertBudget(BudgetEntity(id = id, categoryId = categoryId, amount = amount))
        }
    }

    fun deleteBudget(id: String, categoryId: String, amount: Long) {
        viewModelScope.launch {
            delay(500)
            budgetDao.deleteBudget(BudgetEntity(id = id, categoryId = categoryId, amount = amount))
        }
    }
}
