package com.example.myapplication.ai.models

import com.google.gson.annotations.SerializedName

data class TransactionExtracted(
    @SerializedName("amount")
    val amount: Long = 0,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("note")
    val note: String? = null
)
