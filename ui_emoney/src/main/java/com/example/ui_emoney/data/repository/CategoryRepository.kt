package com.example.ui_emoney.data.repository

import com.example.ui_emoney.data.network.ApiService

class CategoryRepository(private val api: ApiService) {
    suspend fun list() = safeApiCall { api.listCategories() }
}
