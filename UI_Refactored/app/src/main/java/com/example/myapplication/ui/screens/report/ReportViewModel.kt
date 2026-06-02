package com.example.myapplication.ui.screens.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDependencies
import com.example.myapplication.data.network.model.CategoryExpenseResponse
import com.example.myapplication.data.network.model.MonthlySummaryResponse
import com.example.myapplication.data.network.model.TransactionResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TrendPoint(
    val label: String,
    val income: Float,
    val expense: Float,
    val normalizedIncome: Float = 0f,   // 0..1 for chart rendering
    val normalizedExpense: Float = 0f
)

data class ReportUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: Int = 1,            // 0=Week, 1=Month, 2=Year
    val categoryBreakdown: List<CategoryExpenseResponse> = emptyList(),
    val trendPoints: List<TrendPoint> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val error: String? = null
) {
    val balance: Double get() = totalIncome - totalExpense
}

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepo = AppDependencies.statisticsRepository
    private val txRepo    = AppDependencies.transactionRepository

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    // Keep reference to cancel in-flight load when period changes fast
    private var loadJob: Job? = null

    init { load(1) }

    fun setPeriod(index: Int) {
        if (_uiState.value.selectedPeriod == index) return
        _uiState.value = _uiState.value.copy(selectedPeriod = index)
        load(index)
    }

    fun refresh() = load(_uiState.value.selectedPeriod)

    private fun load(periodIndex: Int) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val now      = LocalDate.now()
            val endDate  = now.toString()                           // "yyyy-MM-dd"
            val startDate = when (periodIndex) {
                0    -> now.minusDays(6).toString()                 // last 7 days
                1    -> now.withDayOfMonth(1).toString()            // 1st of month
                else -> now.withDayOfYear(1).toString()             // 1st of year
            }

            // ── Fetch data ────────────────────────────────────────────────────
            val breakdownResult = statsRepo.getCategoryBreakdown(startDate, endDate)
            val txResult        = txRepo.list(startDate = startDate, endDate = endDate, size = 500)

            // For year view we also need monthly summary for the trend
            val monthlyResult = if (periodIndex == 2) statsRepo.getMonthlySummary(now.year)
                                else Result.success(emptyList())

            val breakdown    = breakdownResult.getOrNull() ?: emptyList()
            val transactions = txResult.getOrNull()?.content ?: emptyList()
            val monthly      = monthlyResult.getOrNull() ?: emptyList()

            // ── Totals ────────────────────────────────────────────────────────
            val totalIncome: Double
            val totalExpense: Double
            if (periodIndex == 2) {
                // Year: sum from monthly summary (already aggregated by server)
                totalIncome  = monthly.sumOf { it.income }
                totalExpense = monthly.sumOf { it.expense }
            } else {
                // Week / Month: sum from transaction list
                totalIncome  = transactions.filter { it.isIncome() }.sumOf { it.amount }
                totalExpense = transactions.filter { it.isExpense() }.sumOf { it.amount }
            }

            // ── Trend points ──────────────────────────────────────────────────
            val rawPoints: List<TrendPoint> = when (periodIndex) {
                0 -> buildWeekTrend(now, transactions)
                1 -> buildMonthTrend(now, transactions)
                else -> buildYearTrend(monthly)
            }
            val trendPoints = normalizeTrend(rawPoints)

            // ── Compose state ─────────────────────────────────────────────────
            val firstError = breakdownResult.exceptionOrNull()?.message
                ?: txResult.exceptionOrNull()?.message
                ?: monthlyResult.exceptionOrNull()?.message

            _uiState.value = _uiState.value.copy(
                isLoading         = false,
                categoryBreakdown = breakdown,
                trendPoints       = trendPoints,
                totalIncome       = totalIncome,
                totalExpense      = totalExpense,
                error             = firstError
            )
        }
    }

    fun exportExcel() {
        viewModelScope.launch {
            val result = statsRepo.exportExcel()
            handleExportResult(result, "report.xlsx")
        }
    }

    fun exportPdf() {
        viewModelScope.launch {
            val result = statsRepo.exportPdf()
            handleExportResult(result, "report.pdf")
        }
    }

    private fun handleExportResult(result: Result<okhttp3.ResponseBody>, fileName: String) {
        if (result.isSuccess) {
            val body = result.getOrNull()
            if (body != null) {
                val saved = saveFileToDownloads(body, fileName)
                if (saved) {
                    _uiState.value = _uiState.value.copy(error = "Đã lưu $fileName vào thư mục Downloads")
                } else {
                    _uiState.value = _uiState.value.copy(error = "Lỗi khi lưu file $fileName")
                }
            } else {
                _uiState.value = _uiState.value.copy(error = "Export failed: Phản hồi rỗng")
            }
        } else {
            _uiState.value = _uiState.value.copy(error = "Export failed: ${result.exceptionOrNull()?.message}")
        }
    }

    private fun saveFileToDownloads(body: okhttp3.ResponseBody, fileName: String): Boolean {
        return try {
            val context = getApplication<Application>()
            val resolver = context.contentResolver
            
            // For Android Q and above, use MediaStore
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    val mimeType = if (fileName.endsWith(".pdf")) "application/pdf" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                }
                
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        body.byteStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    true
                } else {
                    false
                }
            } else {
                // For older Android versions
                val target = java.io.File(
                    android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS),
                    fileName
                )
                target.outputStream().use { outputStream ->
                    body.byteStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ── Trend builders ────────────────────────────────────────────────────────

    /** Day-by-day for the last 7 days. */
    private fun buildWeekTrend(
        now: LocalDate,
        transactions: List<TransactionResponse>
    ): List<TrendPoint> = (6 downTo 0).map { daysAgo ->
        val date = now.minusDays(daysAgo.toLong())
        val label = "${date.dayOfMonth}/${date.monthValue}"
        val dayTx = transactions.filter { tx ->
            // transactionDate may be full ISO datetime "2024-05-14T..." or plain "2024-05-14"
            tx.transactionDate.startsWith(date.toString())
        }
        TrendPoint(
            label   = label,
            income  = dayTx.filter { it.isIncome() }.sumOf { it.amount }.toFloat(),
            expense = dayTx.filter { it.isExpense() }.sumOf { it.amount }.toFloat()
        )
    }

    /**
     * Group by 5-day buckets to keep the chart readable.
     * Labels: "1-5", "6-10", … Last bucket may be shorter (e.g. "26-31").
     */
    private fun buildMonthTrend(
        now: LocalDate,
        transactions: List<TransactionResponse>
    ): List<TrendPoint> {
        val daysInMonth = now.lengthOfMonth()
        val buckets = mutableListOf<TrendPoint>()
        var day = 1
        while (day <= daysInMonth) {
            val bucketEnd = minOf(day + 4, daysInMonth)
            val label = if (day == bucketEnd) "$day" else "$day-$bucketEnd"
            val bucketTx = transactions.filter { tx ->
                runCatching {
                    val d = LocalDate.parse(tx.transactionDate.take(10))
                    d.monthValue == now.monthValue && d.dayOfMonth in day..bucketEnd
                }.getOrDefault(false)
            }
            buckets.add(TrendPoint(
                label   = label,
                income  = bucketTx.filter { it.isIncome() }.sumOf { it.amount }.toFloat(),
                expense = bucketTx.filter { it.isExpense() }.sumOf { it.amount }.toFloat()
            ))
            day += 5
        }
        return buckets
    }

    /** One entry per month from the monthly summary endpoint. */
    private fun buildYearTrend(monthly: List<MonthlySummaryResponse>): List<TrendPoint> =
        (1..12).map { m ->
            val data = monthly.find { it.month == m }
            TrendPoint(
                label   = m.toString(),
                income  = (data?.income  ?: 0.0).toFloat(),
                expense = (data?.expense ?: 0.0).toFloat()
            )
        }

    /** Normalize income & expense independently to 0..1 based on overall max value. */
    private fun normalizeTrend(points: List<TrendPoint>): List<TrendPoint> {
        val maxVal = points.maxOfOrNull { maxOf(it.income, it.expense) }?.takeIf { it > 0 } ?: 1f
        return points.map { p ->
            p.copy(
                // Use a slightly more aggressive normalization so small values are visible
                normalizedIncome  = (p.income  / maxVal).coerceIn(0f, 1f),
                normalizedExpense = (p.expense / maxVal).coerceIn(0f, 1f)
            )
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private fun TransactionResponse.isIncome()  = type.uppercase() == "INCOME"
    private fun TransactionResponse.isExpense() = type.uppercase() == "EXPENSE"
}