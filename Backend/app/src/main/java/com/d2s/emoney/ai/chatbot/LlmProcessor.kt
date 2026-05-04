package com.d2s.emoney.ai.chatbot

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.d2s.emoney.ai.models.TransactionExtracted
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
    private val client: OkHttpClient
    private val gson: Gson

    interface LlmCallback {
        fun onSuccess(transactions: MutableList<TransactionExtracted?>?)
        fun onError(error: String?)
    }

    interface ModelsCallback {
        fun onSuccess(models: List<String>)
        fun onError(error: String?)
    }

    init {
        this.client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        this.gson = Gson()
    }

    /**
     * Kiểm tra các model có sẵn trong API Gemini
     * Hữu ích để xác định model nào có thể dùng
     */
    fun listAvailableModels(callback: ModelsCallback) {
        val listModelsUrl = "https://generativelanguage.googleapis.com/v1beta/models?key=$API_KEY"
        val request = Request.Builder().url(listModelsUrl).get().build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback.onError("Lỗi kết nối: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val rawResponse = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    try {
                        val jsonResponse = gson.fromJson(rawResponse, JsonObject::class.java)
                        val modelsArray: JsonArray? = jsonResponse.getAsJsonArray("models")
                        val modelNames = mutableListOf<String>()

                        modelsArray?.forEach { element ->
                            val modelObj = element.asJsonObject
                            val name = modelObj.get("name")?.asString ?: ""
                            val displayName = modelObj.get("displayName")?.asString ?: name
                            modelNames.add(displayName)
                            Log.d("LlmProcessor", "Có sẵn: $displayName ($name)")
                        }

                        callback.onSuccess(modelNames)
                    } catch (e: Exception) {
                        callback.onError("Lỗi parse danh sách model: ${e.message}")
                    }
                } else {
                    callback.onError("Lỗi API (${response.code}): $rawResponse")
                }
            }
        })
    }

    fun processTextToJson(userInputOrReceiptText: String?, callback: LlmCallback) {
        val prompt = """
                        Bạn là một chuyên gia tài chính. Hãy đọc văn bản sau và trích xuất TẤT CẢ các khoản chi tiêu.
                        YÊU CẦU BẮT BUỘC:
                                1. Trả về DUY NHẤT một mảng JSON sạch, tuyệt đối không có markdown (như ```json) hay text giải thích.
                                2. Phải trích xuất ĐẦY ĐỦ mọi giao dịch có trong câu (Ví dụ câu có 2 khoản chi thì mảng phải có 2 objects).
                                3. Tự động quy đổi tiền tệ ra số nguyên: 'k' = 1000, 'm'/'tr'/'củ' = 1000000 (Ví dụ: "100k" -> 100000, "1m" -> 1000000).
                                4. Cấu trúc mỗi object phải đúng như sau: {"amount": số nguyên, "category": "Ăn uống"|"Đi lại"|"Mua sắm"|"Hóa đơn"|"Khác", "note": "tên món"}.
                                5. Nếu câu không chứa thông tin chi tiêu nào, trả về [].
    
    Văn bản cần xử lý: "$userInputOrReceiptText"
""".trimIndent()

        sendRequest(prompt, null, callback)
    }

    fun processImageToJson(bitmap: Bitmap, callback: LlmCallback) {
        val prompt =
            "Bạn là trợ lý tài chính. Hãy trích xuất danh sách chi tiêu từ hình ảnh hóa đơn sau.\n" +
                    "YÊU CẦU:\n" +
                    "1. Trả về DUY NHẤT một mảng JSON sạch, không kèm giải thích hay markdown.\n" +
                    "2. Nếu không có thông tin chi tiêu, trả về [].\n" +
                    "3. Cấu trúc mỗi object: {\"amount\": số nguyên, \"category\": \"Ăn uống\"|\"Đi lại\"|\"Mua sắm\"|\"Hóa đơn\"|\"Khác\", \"note\": \"tên món\"}."

        try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            val base64Image = Base64.encodeToString(byteArray, Base64.NO_WRAP)
            sendRequest(prompt, base64Image, callback)
        } catch (e: Exception) {
            callback.onError("Lỗi xử lý ảnh: ${e.message}")
        }
    }

    private fun sendRequest(
        textPrompt: String,
        base64Image: String?,
        callback: LlmCallback
    ) {
        try {
            val jsonBody = JSONObject()
            val contents = JSONArray()
            val content = JSONObject()
            val parts = JSONArray()

            // Text part
            val textPart = JSONObject()
            textPart.put("text", textPrompt)
            parts.put(textPart)

            // Image part (nếu có)
            if (base64Image != null) {
                val imagePart = JSONObject()
                val inlineData = JSONObject()
                inlineData.put("mimeType", "image/jpeg")
                inlineData.put("data", base64Image)
                imagePart.put("inlineData", inlineData)
                parts.put(imagePart)
            }

            content.put("parts", parts)
            contents.put(content)
            jsonBody.put("contents", contents)

            val body = jsonBody.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request: Request = Request.Builder().url(getCurrentUrl()).post(body).build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    callback.onError("Lỗi kết nối: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    val rawResponse = response.body?.string() ?: ""
                    if (response.isSuccessful) {
                        try {
                            val jsonResponse = JSONObject(rawResponse)
                            var aiText = jsonResponse.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text").trim()

                            // Xử lý cắt Markdown nếu có
                            if (aiText.contains("```json")) {
                                aiText = aiText.substring(aiText.indexOf("```json") + 7)
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"))
                            } else if (aiText.contains("```")) {
                                aiText = aiText.substring(aiText.indexOf("```") + 3)
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"))
                            }
                            aiText = aiText.trim()

                            val listType = object :
                                TypeToken<MutableList<TransactionExtracted?>?>() {}.getType()
                            val results =
                                gson.fromJson<MutableList<TransactionExtracted?>?>(aiText, listType)
                            callback.onSuccess(results ?: ArrayList())
                        } catch (e: Exception) {
                            callback.onError("Lỗi Parse AI: ${e.message}\nRaw: $rawResponse")
                        }
                    } else {
                        callback.onError("Lỗi API (${response.code}): $rawResponse")
                    }
                }
            })
        } catch (e: Exception) {
            callback.onError("Lỗi: ${e.message}")
        }
    }

    companion object {
        private const val API_KEY = "AQ.Ab8RN6L70R8ucxtE9MeTWOnXxtKVVKHbpc-4rsedwwW6QrN0Sg"
        private const val API_BASE = "https://generativelanguage.googleapis.com/v1beta"
        private const val MODEL_NAME = "gemini-flash-latest"
        private fun getCurrentUrl(): String {
            return "$API_BASE/models/$MODEL_NAME:generateContent?key=$API_KEY"
        }
    }
}
