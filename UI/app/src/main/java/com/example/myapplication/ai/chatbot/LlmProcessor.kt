package com.example.myapplication.ai.chatbot

import android.graphics.Bitmap
import android.util.Base64
import com.example.myapplication.ai.models.TransactionExtracted
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class LlmProcessor {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    interface LlmCallback {
        fun onSuccess(transactions: List<TransactionExtracted>)
        fun onError(error: String?)
    }

    interface ModelsCallback {
        fun onSuccess(models: List<String>)
        fun onError(error: String?)
    }

    fun listAvailableModels(callback: ModelsCallback) {
        val request = Request.Builder().url("$API_BASE/models?key=$API_KEY").get().build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback.onError("Lỗi kết nối: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val rawResponse = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    callback.onError("Lỗi API (${response.code}): $rawResponse")
                    return
                }

                try {
                    val jsonResponse = gson.fromJson(rawResponse, JsonObject::class.java)
                    val modelsArray: JsonArray? = jsonResponse.getAsJsonArray("models")
                    val modelNames = modelsArray?.mapNotNull { element ->
                        element.asJsonObject.get("displayName")?.asString
                            ?: element.asJsonObject.get("name")?.asString
                    }.orEmpty()
                    callback.onSuccess(modelNames)
                } catch (e: Exception) {
                    callback.onError("Lỗi parse danh sách model: ${e.message}")
                }
            }
        })
    }

    fun processTextToJson(userInputOrReceiptText: String?, callback: LlmCallback) {
        val prompt = """
            Bạn là chuyên gia tài chính trong ứng dụng quản lý chi tiêu.
            Hãy đọc văn bản sau và trích xuất TẤT CẢ giao dịch thu/chi.

            YÊU CẦU BẮT BUỘC:
            1. Trả về DUY NHẤT một mảng JSON sạch, không markdown, không giải thích.
            2. Mỗi object có dạng:
               {"amount": số nguyên, "type": "INCOME"|"EXPENSE", "category": "Food & Drink"|"Transport"|"Shopping"|"Entertainment"|"Health"|"Bills & Utilities"|"Education"|"Salary"|"Freelance"|"Investment"|"Gift"|"Other", "note": "mô tả ngắn"}
            3. Quy đổi tiền Việt:
               "k"/"nghìn"/"ngàn" = 1000
               "m"/"tr"/"triệu"/"củ" = 1000000
               "l"/"lít"/"loét"/"xị" = 100000
            4. Các từ như "nhận lương", "lương", "thưởng", "được chuyển", "thu nhập", "bán được" là INCOME.
            5. Các từ như "ăn", "mua", "trả", "đóng", "chi", "thanh toán" là EXPENSE.
            6. Nếu là hóa đơn, ưu tiên tổng tiền phải trả; bỏ qua CASH/CHANGE/tiền khách đưa/tiền thối.
            7. Nếu không có giao dịch, trả về [].

            Văn bản cần xử lý: "$userInputOrReceiptText"
        """.trimIndent()

        sendRequest(prompt, null, callback)
    }

    fun processImageToJson(bitmap: Bitmap, callback: LlmCallback) {
        val prompt = """
            Bạn là trợ lý tài chính. Hãy đọc ảnh hóa đơn và trích xuất giao dịch.
            Trả về DUY NHẤT một mảng JSON sạch, không markdown, không giải thích.
            Mỗi object:
            {"amount": số nguyên, "type": "EXPENSE", "category": "Food & Drink"|"Transport"|"Shopping"|"Entertainment"|"Health"|"Bills & Utilities"|"Education"|"Other", "note": "tên cửa hàng hoặc mô tả"}
            Ưu tiên tổng tiền phải trả. Không lấy CASH, CHANGE, tiền khách đưa, tiền thối.
            Nếu không tìm thấy giao dịch, trả về [].
        """.trimIndent()

        try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, byteArrayOutputStream)
            val base64Image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.NO_WRAP)
            sendRequest(prompt, base64Image, callback)
        } catch (e: Exception) {
            callback.onError("Lỗi xử lý ảnh: ${e.message}")
        }
    }

    private fun sendRequest(textPrompt: String, base64Image: String?, callback: LlmCallback) {
        try {
            val jsonBody = JSONObject()
            val contents = JSONArray()
            val content = JSONObject()
            val parts = JSONArray()

            parts.put(JSONObject().put("text", textPrompt))
            if (base64Image != null) {
                parts.put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject()
                            .put("mimeType", "image/jpeg")
                            .put("data", base64Image)
                    )
                )
            }

            content.put("parts", parts)
            contents.put(content)
            jsonBody.put("contents", contents)
            jsonBody.put("generationConfig", JSONObject().put("temperature", 0.1))

            val body = jsonBody.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(currentUrl()).post(body).build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    callback.onError("Lỗi kết nối: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    val rawResponse = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        callback.onError("Lỗi API (${response.code}): $rawResponse")
                        return
                    }

                    try {
                        val aiText = JSONObject(rawResponse)
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                            .cleanJsonMarkdown()

                        val listType = object : TypeToken<List<TransactionExtracted>>() {}.type
                        val results: List<TransactionExtracted> = gson.fromJson(aiText, listType) ?: emptyList()
                        callback.onSuccess(results)
                    } catch (e: Exception) {
                        callback.onError("Lỗi Parse AI: ${e.message}\nRaw: $rawResponse")
                    }
                }
            })
        } catch (e: Exception) {
            callback.onError("Lỗi: ${e.message}")
        }
    }

    private fun String.cleanJsonMarkdown(): String {
        var text = trim()
        if (text.contains("```json")) {
            text = text.substringAfter("```json").substringBeforeLast("```")
        } else if (text.contains("```")) {
            text = text.substringAfter("```").substringBeforeLast("```")
        }
        return text.trim()
    }

    companion object {
        private const val API_KEY = "AIzaSyDADUdnmmSKBMksrUtNU3ulieq3mE0VkjU"
        private const val API_BASE = "https://generativelanguage.googleapis.com/v1beta"
        private const val MODEL_NAME = "gemini-2.5-flash"
        private fun currentUrl(): String = "$API_BASE/models/$MODEL_NAME:generateContent?key=$API_KEY"
    }
}
