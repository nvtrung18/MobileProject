package com.example.myapplication.data.repository

import com.example.myapplication.data.network.RetrofitClient
import com.example.myapplication.data.network.model.ChatRequest
import com.example.myapplication.data.network.model.ChatResponse
import com.example.myapplication.data.network.model.ParseReceiptRequest
import com.example.myapplication.data.network.model.ParseReceiptResponse

class AiRepository {
    private val api = RetrofitClient.apiService

    /** Send a chat message, returns the AI reply text. */
    suspend fun chat(message: String): Result<ChatResponse> = safeApiCall {
        val resp = api.chat(ChatRequest(message))
        if (resp.isSuccessful && resp.body() != null) {
            resp.body()!!
        } else {
            throw Exception("Chat error ${resp.code()}: ${resp.message()}")
        }
    }

    /** Send OCR text, returns parsed receipt fields. */
    suspend fun parseReceipt(ocrText: String): Result<ParseReceiptResponse> = safeApiCall {
        val resp = api.parseReceipt(ParseReceiptRequest(ocrText))
        if (resp.isSuccessful && resp.body() != null) {
            resp.body()!!
        } else {
            throw Exception("Parse error ${resp.code()}: ${resp.message()}")
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
