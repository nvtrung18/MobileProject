package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService

class StatisticsRepository(private val api: ApiService) {
    suspend fun getDashboard()                                              = safeApiCall { api.getDashboard() }
    suspend fun getMonthlySummary(year: Int)                               = safeApiCall { api.getMonthlySummary(year) }
    suspend fun getCategoryBreakdown(startDate: String, endDate: String)   = safeApiCall { api.getCategoryBreakdown(startDate, endDate) }

    suspend fun exportExcel() = safeFileApiCall { api.exportExcel() }
    suspend fun exportPdf()   = safeFileApiCall { api.exportPdf() }
}
