package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiService

class CategoryRepository(private val api: ApiService) {
    suspend fun list() = safeApiCall { api.listCategories() }
}
