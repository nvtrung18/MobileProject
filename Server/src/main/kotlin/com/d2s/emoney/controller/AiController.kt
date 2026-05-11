package com.d2s.emoney.controller

import com.d2s.emoney.ai.GeminiService
import com.d2s.emoney.dto.ChatRequest
import com.d2s.emoney.dto.ChatResponse
import com.d2s.emoney.dto.ParseReceiptRequest
import com.d2s.emoney.dto.ParseReceiptResponse
import com.d2s.emoney.security.AuthenticatedUser
import com.d2s.emoney.service.StatisticsService
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/ai")
class AiController(
    private val geminiService: GeminiService,
    private val statisticsService: StatisticsService
) {
    private val log = LoggerFactory.getLogger(AiController::class.java)

    /**
     * POST /api/ai/chat
     *
     * Sends the user message to Gemini with the user's current financial
     * summary as context so the AI can give personalized answers.
     * Uses AuthenticatedUser (the actual principal type set by JwtAuthFilter)
     * instead of UserDetails — the JWT already carries the userId.
     */
    @PostMapping("/chat")
    fun chat(
        @RequestBody request: ChatRequest,
        @AuthenticationPrincipal user: AuthenticatedUser?
    ): ResponseEntity<ChatResponse> {
        // Build a short financial context string for the AI
        val context = if (user != null) {
            try {
                val dashboard = statisticsService.getDashboard(user.id)
                "income=${dashboard.monthlyIncome.toLong()}, " +
                "expense=${dashboard.monthlyExpense.toLong()}, " +
                "balance=${dashboard.monthlyBalance.toLong()}, " +
                "activeBudgets=${dashboard.activeBudgets}, " +
                "activeGoals=${dashboard.activeGoals}"
            } catch (e: Exception) {
                log.warn("Could not build financial context: ${e.message}")
                null
            }
        } else null

        val reply = geminiService.chat(request.message, context ?: request.context)
        return ResponseEntity.ok(ChatResponse(reply))
    }

    /**
     * POST /api/ai/parse-receipt
     *
     * Accepts raw OCR text extracted by ML Kit on the Android device and
     * returns structured transaction fields (amount, category, date, note).
     */
    @PostMapping("/parse-receipt")
    fun parseReceipt(
        @RequestBody request: ParseReceiptRequest,
        @AuthenticationPrincipal user: AuthenticatedUser?
    ): ResponseEntity<ParseReceiptResponse> {
        val result = geminiService.parseReceipt(request.ocrText)
        return ResponseEntity.ok(result)
    }
}
