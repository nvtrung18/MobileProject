package com.example.myapplication.ui.screens.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.BudgetRequest
import com.example.myapplication.data.network.model.BudgetResponse
import com.example.myapplication.data.network.model.BudgetStatusResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

import com.example.myapplication.data.network.model.CategoryResponse

data class BudgetUiState(
    val isLoading: Boolean = true,
    val budgets: List<BudgetResponse> = emptyList(),
    val statusMap: Map<Long, BudgetStatusResponse> = emptyMap(),
    val categories: List<CategoryResponse> = emptyList(),
    val error: String? = null,
    val actionSuccess: Boolean = false
)

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppDependencies.budgetRepository
    private val catRepo = AppDependencies.categoryRepository

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // Parallel load budgets and categories
            val categoriesResult = catRepo.list()
            val budgetsResult = repo.list()
            
            val categories = categoriesResult.getOrDefault(emptyList()).filter { it.type == "EXPENSE" }
            
            budgetsResult.fold(
                onSuccess = { budgets ->
                    // Load status for each budget
                    val statusMap = mutableMapOf<Long, BudgetStatusResponse>()
                    budgets.forEach { b ->
                        repo.getStatus(b.id).onSuccess { statusMap[b.id] = it }
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        budgets   = budgets,
                        statusMap = statusMap,
                        categories = categories
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = it.message, categories = categories)
                }
            )
        }
    }

    fun create(limitAmount: Double, categoryId: Long?, name: String?) {
        val now = LocalDate.now()
        val request = BudgetRequest(limitAmount, name, now.monthValue, now.year.toInt(), categoryId)
        viewModelScope.launch {
            repo.create(request).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }

    fun update(id: Long, limitAmount: Double, categoryId: Long?, name: String?) {
        val existing = _uiState.value.budgets.find { it.id == id } ?: return
        val request = BudgetRequest(limitAmount, name, existing.month, existing.year.toInt(), categoryId)
        viewModelScope.launch {
            repo.update(id, request).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repo.delete(id).fold(
                onSuccess = { load() },
                onFailure = { _uiState.value = _uiState.value.copy(error = it.message) }
            )
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}
