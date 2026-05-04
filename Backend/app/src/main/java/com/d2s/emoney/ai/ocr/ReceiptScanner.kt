package com.d2s.emoney.ai.ocr

import android.graphics.Bitmap
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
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

class ReceiptScanner {
    private val client: OkHttpClient
    private val gson: Gson

    interface OcrCallback {
        fun onSuccess(rawText: String?)
        fun onError(errorMessage: String?)
    }

    init {
        this.client = OkHttpClient()
        this.gson = Gson()
    }

    fun extractTextFromImage(bitmap: Bitmap, callback: OcrCallback) {
        try {
            // Convert bitmap to base64
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            val base64Image = Base64.encodeToString(byteArray, Base64.NO_WRAP)

            // Create JSON request
            val request = JSONObject()
            val requests = JSONArray()
            val imageRequest = JSONObject()
            val image = JSONObject()
            image.put("content", base64Image)
            imageRequest.put("image", image)
            val features = JSONArray()
            val feature = JSONObject()
            feature.put("type", "TEXT_DETECTION")
            features.put(feature)
            imageRequest.put("features", features)
            requests.put(imageRequest)
            request.put("requests", requests)

            val body = request.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val httpRequest: Request = Request.Builder().url(URL).post(body).build()

            client.newCall(httpRequest).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    callback.onError("Lỗi kết nối: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    val rawResponse = response.body?.string() ?: ""
                    if (response.isSuccessful) {
                        try {
                            val jsonResponse =
                                gson.fromJson(rawResponse, JsonObject::class.java)
                            val text = jsonResponse.getAsJsonArray("responses")
                                .get(0).asJsonObject
                                .getAsJsonArray("textAnnotations")
                                .get(0).asJsonObject
                                .get("description").asString

                            if (text == null || text.trim().isEmpty()) {
                                callback.onError("Không tìm thấy chữ nào trên hóa đơn.")
                            } else {
                                callback.onSuccess(text)
                            }
                        } catch (e: Exception) {
                            callback.onError("Lỗi parse OCR: ${e.message}")
                        }
                    } else {
                        callback.onError("Lỗi API OCR (${response.code}): $rawResponse")
                    }
                }
            })
        } catch (e: Exception) {
            callback.onError("Lỗi: ${e.message}")
        }
    }

    companion object {
        private const val API_KEY = "AQ.Ab8RN6L70R8ucxtE9MeTWOnXxtKVVKHbpc-4rsedwwW6QrN0Sg"
        private val URL = "https://vision.googleapis.com/v1/images:annotate?key=$API_KEY"
    }
}
