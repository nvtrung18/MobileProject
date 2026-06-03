package com.example.myapplication.data.repository

import retrofit2.Response

/** Maps a Retrofit Response into a Result<T>, handling HTTP errors and exceptions uniformly. */
suspend fun <T> safeApiCall(call: suspend () -> Response<com.example.myapplication.data.network.model.ApiResponse<T>>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: "Phản hồi không hợp lệ từ máy chủ"))
            }
        } else {
            // Attempt to parse server error message first
            val errorBodyString = try { response.errorBody()?.string() } catch (e: Exception) { null }
            val serverMessage = if (!errorBodyString.isNullOrEmpty()) {
                try {
                    val gson = com.google.gson.Gson()
                    val apiResponse = gson.fromJson(errorBodyString, com.example.myapplication.data.network.model.ApiResponse::class.java)
                    apiResponse?.message
                } catch (e: Exception) {
                    null
                }
            } else null

            val errorMsg = if (!serverMessage.isNullOrEmpty()) {
                if (serverMessage == "Invalid credentials" || serverMessage.contains("credentials", ignoreCase = true)) {
                    "Sai email hoặc mật khẩu"
                } else {
                    serverMessage
                }
            } else {
                val rawUrl = response.raw().request.url.toString()
                when (response.code()) {
                    400 -> "Dữ liệu không hợp lệ"
                    401 -> {
                        if (rawUrl.contains("/api/auth/login")) {
                            "Sai email hoặc mật khẩu"
                        } else {
                            "Phiên đăng nhập hết hạn, vui lòng đăng nhập lại"
                        }
                    }
                    403 -> "Không có quyền truy cập"
                    404 -> "Không tìm thấy dữ liệu"
                    409 -> "Dữ liệu đã tồn tại"
                    500 -> "Lỗi máy chủ nội bộ"
                    else -> "Lỗi (${response.code()})"
                }
            }
            Result.failure(Exception(errorMsg))
        }
    } catch (e: java.net.ConnectException) {
        Result.failure(Exception("Không thể kết nối tới máy chủ"))
    } catch (e: java.net.SocketTimeoutException) {
        Result.failure(Exception("Máy chủ phản hồi quá chậm"))
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "Lỗi không xác định"))
    }
}

/** Specific version for file downloads (direct ResponseBody) */
suspend fun safeFileApiCall(call: suspend () -> Response<okhttp3.ResponseBody>): Result<okhttp3.ResponseBody> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Result.success(body)
            else Result.failure(Exception("Phản hồi rỗng"))
        } else {
            Result.failure(Exception("Lỗi tải file (${response.code()})"))
        }
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "Lỗi kết nối"))
    }
}
