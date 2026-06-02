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
            val errorMsg = when (response.code()) {
                400 -> "Dữ liệu không hợp lệ"
                401 -> "Phiên đăng nhập hết hạn, vui lòng đăng nhập lại"
                403 -> "Không có quyền truy cập"
                404 -> "Không tìm thấy dữ liệu"
                409 -> "Dữ liệu đã tồn tại"
                500 -> "Lỗi máy chủ nội bộ"
                else -> "Lỗi (${response.code()})"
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
