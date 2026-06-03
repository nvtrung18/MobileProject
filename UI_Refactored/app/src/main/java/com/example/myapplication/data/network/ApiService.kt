package com.example.myapplication.data.network

import com.example.myapplication.data.network.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponse>>

    /** Synchronous (non-suspend) call used by the OkHttp Authenticator on its own thread */
    @POST("api/auth/refresh")
    fun refreshToken(@Body request: RefreshTokenRequest): Call<ApiResponse<AuthResponse>>

    @PUT("api/auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<AuthResponse>>

    @PUT("api/auth/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>

    // ── Statistics / Dashboard ────────────────────────────────────────────────
    @GET("api/statistics/dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardResponse>>

    @GET("api/statistics/monthly")
    suspend fun getMonthlySummary(
        @Query("year") year: Int
    ): Response<ApiResponse<List<MonthlySummaryResponse>>>

    @GET("api/statistics/by-category")
    suspend fun getCategoryBreakdown(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): Response<ApiResponse<List<CategoryExpenseResponse>>>

    // ── Transactions ──────────────────────────────────────────────────────────
    @GET("api/transactions")
    suspend fun listTransactions(
        @Query("categoryId") categoryId: Long? = null,
        @Query("type") type: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponse<PageResponse<TransactionResponse>>>

    @GET("api/transactions/{id}")
    suspend fun getTransaction(@Path("id") id: Long): Response<ApiResponse<TransactionResponse>>

    @POST("api/transactions")
    suspend fun createTransaction(@Body request: TransactionRequest): Response<ApiResponse<TransactionResponse>>

    @PUT("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Long,
        @Body request: TransactionRequest
    ): Response<ApiResponse<TransactionResponse>>

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET("api/transactions/summary")
    suspend fun getTransactionSummary(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): Response<ApiResponse<TransactionSummaryResponse>>

    // ── Budgets ───────────────────────────────────────────────────────────────
    @GET("api/budgets")
    suspend fun listBudgets(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<ApiResponse<List<BudgetResponse>>>

    @GET("api/budgets/{id}/status")
    suspend fun getBudgetStatus(@Path("id") id: Long): Response<ApiResponse<BudgetStatusResponse>>

    @POST("api/budgets")
    suspend fun createBudget(@Body request: BudgetRequest): Response<ApiResponse<BudgetResponse>>

    @PUT("api/budgets/{id}")
    suspend fun updateBudget(
        @Path("id") id: Long,
        @Body request: BudgetRequest
    ): Response<ApiResponse<BudgetResponse>>

    @DELETE("api/budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // ── Savings Goals ─────────────────────────────────────────────────────────
    @GET("api/goals")
    suspend fun listGoals(): Response<ApiResponse<List<SavingsGoalResponse>>>

    @POST("api/goals")
    suspend fun createGoal(@Body request: SavingsGoalRequest): Response<ApiResponse<SavingsGoalResponse>>

    @PATCH("api/goals/{id}/contribute")
    suspend fun contribute(
        @Path("id") id: Long,
        @Body request: ContributeRequest
    ): Response<ApiResponse<SavingsGoalResponse>>

    @DELETE("api/goals/{id}")
    suspend fun deleteGoal(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // ── Categories ────────────────────────────────────────────────────────────
    @GET("api/categories")
    suspend fun listCategories(): Response<ApiResponse<List<CategoryResponse>>>

    // ── Notifications ─────────────────────────────────────────────────────────
    @GET("api/notifications")
    suspend fun listNotifications(): Response<ApiResponse<List<NotificationResponse>>>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @POST("api/notifications/fcm-token")
    suspend fun registerFcmToken(@Body request: FcmTokenRequest): Response<ApiResponse<Unit>>

    @HTTP(method = "DELETE", path = "api/notifications/fcm-token", hasBody = true)
    suspend fun unregisterFcmToken(@Body request: FcmTokenRequest): Response<ApiResponse<Unit>>

    // ── AI ────────────────────────────────────────────────────────────────────
    @POST("api/ai/chat")
    suspend fun chat(@Body request: ChatRequest): Response<ChatResponse>

    @POST("api/ai/parse-receipt")
    suspend fun parseReceipt(@Body request: ParseReceiptRequest): Response<ParseReceiptResponse>

    // ── Export ──────────────────────────────────────────────────────────────
    @GET("api/Reports/exportexcel")
    @Streaming
    suspend fun exportExcel(): Response<okhttp3.ResponseBody>

    @GET("api/Reports/export-pdf")
    @Streaming
    suspend fun exportPdf(): Response<okhttp3.ResponseBody>
}
