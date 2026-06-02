package com.example.myapplication.ai.ocr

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
    private val client = OkHttpClient()
    private val gson = Gson()

    interface OcrCallback {
        fun onSuccess(rawText: String?)
        fun onError(errorMessage: String?)
    }

    fun extractTextFromImage(bitmap: Bitmap, callback: OcrCallback) {
        try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, byteArrayOutputStream)
            val base64Image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.NO_WRAP)

            val requestJson = JSONObject()
                .put(
                    "requests",
                    JSONArray().put(
                        JSONObject()
                            .put("image", JSONObject().put("content", base64Image))
                            .put(
                                "features",
                                JSONArray().put(JSONObject().put("type", "TEXT_DETECTION"))
                            )
                    )
                )

            val body = requestJson.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())
            val httpRequest = Request.Builder().url(URL).post(body).build()

            client.newCall(httpRequest).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    callback.onError("Lỗi kết nối OCR: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    val rawResponse = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        callback.onError("Lỗi API OCR (${response.code}): $rawResponse")
                        return
                    }

                    try {
                        val jsonResponse = gson.fromJson(rawResponse, JsonObject::class.java)
                        val responses = jsonResponse.getAsJsonArray("responses")
                        val annotations = responses
                            ?.firstOrNull()
                            ?.asJsonObject
                            ?.getAsJsonArray("textAnnotations")
                        val text = annotations
                            ?.firstOrNull()
                            ?.asJsonObject
                            ?.get("description")
                            ?.asString

                        if (text.isNullOrBlank()) {
                            callback.onError("Không tìm thấy chữ nào trên hóa đơn.")
                        } else {
                            callback.onSuccess(text)
                        }
                    } catch (e: Exception) {
                        callback.onError("Lỗi parse OCR: ${e.message}")
                    }
                }
            })
        } catch (e: Exception) {
            callback.onError("Lỗi OCR: ${e.message}")
        }
    }

    companion object {
        private const val API_KEY = "AQ.Ab8RN6L70R8ucxtE9MeTWOnXxtKVVKHbpc-4rsedwwW6QrN0Sg"
        private const val URL = "https://vision.googleapis.com/v1/images:annotate?key=$API_KEY"
    }
}
