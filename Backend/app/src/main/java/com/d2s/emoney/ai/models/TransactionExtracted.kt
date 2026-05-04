package com.d2s.emoney.ai.models

import com.google.gson.annotations.SerializedName

data class TransactionExtracted(
    @SerializedName("amount")
    val amount: Int = 0,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("note")
    val note: String? = null
) {
    override fun toString(): String {
        return "Transaction [Số tiền=$amount, Danh mục='$category', Ghi chú='$note']"
    }
}
