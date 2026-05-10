package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.model.ContributeRequest
import com.example.myapplication.data.network.model.SavingsGoalRequest

class SavingsGoalRepository(private val api: ApiService) {
    suspend fun list()                                       = safeApiCall { api.listGoals() }
    suspend fun create(request: SavingsGoalRequest)          = safeApiCall { api.createGoal(request) }
    suspend fun contribute(id: Long, amount: Double)         = safeApiCall { api.contribute(id, ContributeRequest(amount)) }
    suspend fun delete(id: Long)                             = safeApiCall { api.deleteGoal(id) }
}
