package com.d2s.emoney.dto

// ── AI Chat ───────────────────────────────────────────────────────────────────

data class ChatRequest(
    val message: String,
    val context: String? = null   // optional: "income=5000000, expense=1200000"
)

data class ChatResponse(
    val reply: String
)

// ── Receipt Parsing ───────────────────────────────────────────────────────────

data class ParseReceiptRequest(
    val ocrText: String           // raw text extracted by ML Kit on Android
)

data class ParseReceiptResponse(
    val amount: Double?,
    val type: String,             // "EXPENSE" | "INCOME"
    val categoryHint: String?,    // e.g. "Food & Drink"
    val note: String?,
    val date: String?,            // ISO date "yyyy-MM-dd" or null
    val confidence: String        // "HIGH" | "MEDIUM" | "LOW"
)
