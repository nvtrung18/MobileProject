package com.d2s.emoney.ai

import com.d2s.emoney.dto.ParseReceiptResponse
import com.google.gson.Gson
import com.google.gson.JsonParser
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.http.*

/**
 * Thin wrapper around the Gemini 1.5 Flash REST API.
 *
 * Set GEMINI_API_KEY environment variable before starting the server.
 * If the key is missing, all calls fall back to graceful stub responses.
 */
@Service
class GeminiService(
    @Value("\${gemini.api-key:}") private val apiKey: String
) {
    private val log  = LoggerFactory.getLogger(GeminiService::class.java)
    private val http = RestTemplate()
    private val gson = Gson()

    private val endpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key="

    private val available get() = apiKey.isNotBlank()

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Send a free-form financial question and get a concise reply.
     * [context] may contain a summary like "income=5000000, expense=1200000".
     */
    fun chat(userMessage: String, context: String?): String {
        if (!available) return stubChatReply(userMessage)

        val systemPrompt = buildChatSystemPrompt(context)
        val prompt = "$systemPrompt\n\nUser: $userMessage\nAssistant:"

        return try {
            val raw = callGemini(prompt)
            raw.trim().ifBlank { "Mình chưa hiểu, bạn có thể hỏi lại không?" }
        } catch (e: Exception) {
            log.warn("Gemini chat error: ${e.message}")
            "Mình đang gặp sự cố kết nối, vui lòng thử lại sau."
        }
    }

    /**
     * Parse raw OCR text from a receipt image and return structured fields.
     */
    fun parseReceipt(ocrText: String): ParseReceiptResponse {
        if (!available) return stubReceiptParse(ocrText)

        val prompt = buildReceiptPrompt(ocrText)

        return try {
            val raw = callGemini(prompt)
            parseReceiptJson(raw)
        } catch (e: Exception) {
            log.warn("Gemini receipt parse error: ${e.message}")
            ParseReceiptResponse(
                amount = null, type = "EXPENSE",
                categoryHint = null, note = ocrText.take(80),
                date = null, confidence = "LOW"
            )
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun callGemini(prompt: String): String {
        val body = mapOf(
            "contents" to listOf(
                mapOf("parts" to listOf(mapOf("text" to prompt)))
            ),
            "generationConfig" to mapOf(
                "temperature" to 0.3,
                "maxOutputTokens" to 512
            )
        )

        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val entity  = HttpEntity(gson.toJson(body), headers)

        val response = http.postForEntity(
            endpoint + apiKey,
            entity,
            String::class.java
        )

        val json = JsonParser.parseString(response.body).asJsonObject
        return json
            .getAsJsonArray("candidates")
            .get(0).asJsonObject
            .getAsJsonObject("content")
            .getAsJsonArray("parts")
            .get(0).asJsonObject
            .get("text").asString
    }

    private fun buildChatSystemPrompt(context: String?) = """
        Bạn là trợ lý tài chính cá nhân thông minh trong ứng dụng quản lý chi tiêu.
        Hãy trả lời ngắn gọn, thân thiện bằng tiếng Việt.
        Chỉ hỗ trợ các chủ đề: chi tiêu, tiết kiệm, ngân sách, đầu tư cá nhân.
        ${if (context != null) "Dữ liệu tài chính người dùng: $context" else ""}
        Không trả lời các chủ đề không liên quan đến tài chính.
    """.trimIndent()

    private fun buildReceiptPrompt(ocrText: String): String {
        val q = "\"\"\""
        return """
            Phân tích văn bản OCR từ hóa đơn sau và trả về JSON.
            
            OCR text:
            $q
            $ocrText
            $q
            
            Trả về JSON với format sau (không có markdown, chỉ JSON thuần):
            {
              "amount": <số tiền dạng số thực, null nếu không tìm thấy>,
              "type": "EXPENSE",
              "categoryHint": <tên danh mục gợi ý bằng tiếng Anh, ví dụ: Food and Drink, Health, Transport>,
              "note": <tên cửaa hàng hoặc mô tả ngắn>,
              "date": <ngày dạng yyyy-MM-dd hoặc null>,
              "confidence": <HIGH nếu amount rõ ràng, MEDIUM nếu ước tính, LOW nếu không chắc>
            }
        """.trimIndent()
    }

    private fun parseReceiptJson(raw: String): ParseReceiptResponse {
        // Strip possible markdown code fences
        val cleaned = raw
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return try {
            gson.fromJson(cleaned, ParseReceiptResponse::class.java)
        } catch (_: Exception) {
            ParseReceiptResponse(
                amount = null, type = "EXPENSE",
                categoryHint = null, note = null,
                date = null, confidence = "LOW"
            )
        }
    }

    // ── Stubs (no API key) ────────────────────────────────────────────────────

    private fun stubChatReply(message: String): String {
        return when {
            message.contains("chi") || message.contains("tiêu") ->
                "📊 Bạn đã chi khoảng 1,200,000đ tháng này. Hãy cài đặt GEMINI_API_KEY để nhận phân tích chi tiết hơn!"
            message.contains("tiết kiệm") ->
                "💰 Mẹo tiết kiệm: lên ngân sách hàng tháng và theo dõi từng danh mục. Cài GEMINI_API_KEY để dùng AI thật!"
            else ->
                "🤖 AI chưa được cấu hình. Hãy thêm GEMINI_API_KEY vào biến môi trường server để dùng chatbot thật."
        }
    }

    private fun stubReceiptParse(ocrText: String) = ParseReceiptResponse(
        amount = null, type = "EXPENSE",
        categoryHint = "Other",
        note = ocrText.take(60).trim(),
        date = null, confidence = "LOW"
    )
}
