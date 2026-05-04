package com.d2s.emoney.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.d2s.emoney.ai.chatbot.LlmProcessor
import com.d2s.emoney.ai.models.TransactionExtracted
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class IntegrationAiTest {

    @Test
    fun testFullFlow_WithRealImage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val processor = LlmProcessor()
        val latch = CountDownLatch(1)

        // Load ảnh từ thư mục assets
        // Đảm bảo file testhoadon.webp hoặc tiendien.jpg tồn tại trong app/src/main/assets/
        val bitmap: Bitmap = try {
            val filename = "test1.webp" // Hoặc "tiendien.jpg" nếu cần
            context.assets.open(filename).use { input ->
                BitmapFactory.decodeStream(input)
            } ?: run {
                fail("Không decode được ảnh $filename")
                return
            }
        } catch (e: Exception) {
            fail("Lỗi: Không tìm thấy file trong assets. Đảm bảo file tồn tại trong app/src/main/assets/. Chi tiết: ${e.message}")
            return
        }

        assertNotNull(bitmap)

        processor.processImageToJson(bitmap, object : LlmProcessor.LlmCallback {
            override fun onSuccess(transactions: MutableList<TransactionExtracted?>?) {
                println("AI Result: $transactions")
                assertNotNull(transactions)
                latch.countDown()
            }

            override fun onError(error: String?) {
                fail("AI Error: $error")
                latch.countDown()
            }
        })

        latch.await(60, TimeUnit.SECONDS)
    }

    @Test
    fun testChatbot_OutOffTopic() {
        val processor = LlmProcessor()
        val latch = CountDownLatch(1)

        val offTopicInput = "Hôm nay thời tiết thế nào?"

        processor.processTextToJson(offTopicInput, object : LlmProcessor.LlmCallback {
            override fun onSuccess(transactions: MutableList<TransactionExtracted?>?) {
                assertTrue(
                    "AI phải trả về [] cho câu hỏi không liên quan tài chính",
                    transactions.isNullOrEmpty()
                )
                println("AI từ chối trả lời lạc đề thành công.")
                latch.countDown()
            }

            override fun onError(error: String?) {
                fail("Lỗi: $error")
                latch.countDown()
            }
        })

        latch.await(20, TimeUnit.SECONDS)
    }
}
