package com.d2s.emoney.controller

import com.d2s.emoney.ai.GeminiService
import com.d2s.emoney.dto.ChatRequest
import com.d2s.emoney.dto.ChatResponse
import com.d2s.emoney.dto.ParseReceiptRequest
import com.d2s.emoney.dto.ParseReceiptResponse
import com.d2s.emoney.repository.UserRepository
import com.d2s.emoney.service.StatisticsService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/ai")
class AiController(
    private val geminiService: GeminiService,
    private val statisticsService: StatisticsService,
    private val userRepository: UserRepository
) {


    /**
     * POST /api/ai/chat
     *
     * Sends the user message to Gemini with the user's current financial
     * summary as context so the AI can give personalized answers.
     */
    @PostMapping("/chat")
    fun chat(
        @RequestBody request: ChatRequest,
        @AuthenticationPrincipal user: UserDetails
    ): ResponseEntity<ChatResponse> {
        // Build a short financial context string for the AI
        val context = try {
            val userId = userRepository.findByEmail(user.username).get().id
            val dashboard = statisticsService.getDashboard(userId)
            "income=${dashboard.monthlyIncome.toLong()}, " +
            "expense=${dashboard.monthlyExpense.toLong()}, " +
            "balance=${dashboard.monthlyBalance.toLong()}, " +
            "activeBudgets=${dashboard.activeBudgets}, " +
            "activeGoals=${dashboard.activeGoals}"
        } catch (_: Exception) { null }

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
        @AuthenticationPrincipal user: UserDetails
    ): ResponseEntity<ParseReceiptResponse> {
        val result = geminiService.parseReceipt(request.ocrText)
        return ResponseEntity.ok(result)
    }
}
