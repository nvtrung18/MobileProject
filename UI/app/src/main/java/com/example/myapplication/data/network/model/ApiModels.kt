package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────────────────────────────

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val fullName: String?)
data class RefreshTokenRequest(val refreshToken: String)
data class UpdateProfileRequest(val fullName: String?, val budgetThreshold: Int? = null)
data class ChangePasswordRequest(val oldPassword: String, val newPassword: String)

data class AuthResponse(
    @SerializedName("accessToken")  val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String?,
    @SerializedName("userId")       val userId: Long,
    @SerializedName("email")        val email: String,
    @SerializedName("fullName")     val fullName: String?,
    @SerializedName("role")         val role: String,
    @SerializedName("budgetThreshold") val budgetThreshold: Int
)

/** Lightweight response returned by POST /api/auth/refresh */
data class RefreshResponse(
    @SerializedName("accessToken")  val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String?
)

// ── API wrapper ───────────────────────────────────────────────────────────────

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String
)

// ── Transactions ──────────────────────────────────────────────────────────────

data class TransactionRequest(
    val amount: Double,
    val type: String,               // "INCOME" | "EXPENSE"
    val transactionDate: String,    // ISO date: "2025-11-15"
    val categoryId: Long?,
    val note: String?
)

data class TransactionResponse(
    val id: Long,
    val categoryId: Long?,
    val categoryName: String?,
    val amount: Double,
    val type: String,
    val transactionDate: String,
    val note: String?,
    val source: String,
    val createdAt: String,
    val updatedAt: String
)

data class TransactionSummaryResponse(
    val totalIncome: Double,
    val totalExpense: Double,
    val balance: Double
)

data class PageResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val number: Int,
    val last: Boolean
)

// ── Statistics / Dashboard ────────────────────────────────────────────────────

data class DashboardResponse(
    val monthlyBalance: Double,
    val monthlyIncome: Double,
    val monthlyExpense: Double,
    val totalBalance: Double,
    val activeBudgets: Int,
    val activeGoals: Long
)

data class MonthlySummaryResponse(
    val month: Int,
    val year: Int,
    val income: Double,
    val expense: Double,
    val balance: Double
)

data class CategoryExpenseResponse(
    val categoryId: Long,
    val categoryName: String,
    val total: Double
)

// ── Budgets ───────────────────────────────────────────────────────────────────

data class BudgetRequest(
    val limitAmount: Double,
    val name: String?,
    val month: Int,
    val year: Int,
    val categoryId: Long?
)

data class BudgetResponse(
    val id: Long,
    val name: String?,
    val categoryId: Long?,
    val categoryName: String?,
    val limitAmount: Double,
    val month: Int,
    val year: Int,
    val createdAt: String
)

data class BudgetStatusResponse(
    val budgetId: Long,
    val limitAmount: Double,
    val spentAmount: Double,
    val remainingAmount: Double,
    val percentUsed: Double
)

// ── Savings Goals ─────────────────────────────────────────────────────────────

data class SavingsGoalRequest(
    val name: String,
    val targetAmount: Double,
    val deadline: String    // ISO date
)

data class ContributeRequest(val amount: Long)

data class SavingsGoalResponse(
    val id: Long,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val deadline: String,
    val isCompleted: Boolean,
    val progressPercent: Double,
    val createdAt: String
)

// ── Categories ────────────────────────────────────────────────────────────────

data class CategoryResponse(
    val id: Long,
    val name: String,
    val type: String,       // "INCOME" | "EXPENSE"
    val color: String?,
    val icon: String?,
    val isGlobal: Boolean
)

// ── Notifications ─────────────────────────────────────────────────────────────

data class NotificationResponse(
    val id: Long,
    val title: String,
    val message: String,
    val type: String?,
    val readStatus: Boolean,
    val createdAt: String
)

data class FcmTokenRequest(
    val token: String
)


// ── AI ────────────────────────────────────────────────────────────────────────

data class ChatRequest(val message: String, val context: String? = null)
data class ChatResponse(val reply: String)

data class ParseReceiptRequest(val ocrText: String)
data class ParseReceiptResponse(
    val amount: Double?,
    val type: String,
    val categoryHint: String?,
    val note: String?,
    val date: String?,
    val confidence: String
)
