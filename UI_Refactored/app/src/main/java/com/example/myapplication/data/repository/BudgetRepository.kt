package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.BudgetRequest

class BudgetRepository(private val api: ApiService) {
    suspend fun list(month: Int? = null, year: Int? = null) = safeApiCall { api.listBudgets(month, year) }
    suspend fun getStatus(id: Long)             = safeApiCall { api.getBudgetStatus(id) }
    suspend fun create(request: BudgetRequest)  = safeApiCall { api.createBudget(request) }
    suspend fun update(id: Long, request: BudgetRequest) = safeApiCall { api.updateBudget(id, request) }
    suspend fun delete(id: Long)                = safeApiCall { api.deleteBudget(id) }
}
