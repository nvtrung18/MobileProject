package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.*

class TransactionRepository(private val api: ApiService) {

    suspend fun list(
        categoryId: Long? = null,
        type: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        page: Int = 0,
        size: Int = 20
    ) = safeApiCall { api.listTransactions(categoryId, type, startDate, endDate, page, size) }

    suspend fun getById(id: Long) = safeApiCall { api.getTransaction(id) }

    suspend fun create(request: TransactionRequest) = safeApiCall { api.createTransaction(request) }

    suspend fun update(id: Long, request: TransactionRequest) = safeApiCall { api.updateTransaction(id, request) }

    suspend fun delete(id: Long) = safeApiCall { api.deleteTransaction(id) }

    suspend fun getSummary(startDate: String, endDate: String) =
        safeApiCall { api.getTransactionSummary(startDate, endDate) }
}
