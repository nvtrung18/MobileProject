package com.d2s.emoney.dto

import java.time.OffsetDateTime

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String = "",
    val timestamp: OffsetDateTime = OffsetDateTime.now()
) {
    companion object {
        fun <T> success(data: T, message: String = "OK") =
            ApiResponse(success = true, data = data, message = message)

        fun <T> error(message: String) =
            ApiResponse<T>(success = false, data = null, message = message)
    }
}
