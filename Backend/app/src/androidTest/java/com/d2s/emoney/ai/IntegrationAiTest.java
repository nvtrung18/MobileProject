package com.d2s.emoney.ai;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.d2s.emoney.ai.chatbot.LlmProcessor;
import com.d2s.emoney.ai.models.TransactionExtracted;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class IntegrationAiTest {

    @Test
    public void testFullFlow_WithRealImage() throws InterruptedException {
        Context context = ApplicationProvider.getApplicationContext();
        LlmProcessor processor = new LlmProcessor();
        CountDownLatch latch = new CountDownLatch(1);

        // Load ảnh từ thư mục assets. 
        // LƯU Ý: Bạn cần copy file testhoadon.webp vào thư mục: 
        // app/src/main/assets/testhoadon.webp
        Bitmap bitmap = null;
        try {
            InputStream is = context.getAssets().open("tiendien.jpg");
            bitmap = BitmapFactory.decodeStream(is);
        } catch (Exception e) {
            fail("Lỗi: Không tìm thấy file trong assets. Hãy đảm bảo bạn đã copy file testhoadon.webp vào thư mục app/src/main/assets/. Chi tiết: " + e.getMessage());
        }

        assertNotNull(bitmap);

        processor.processImageToJson(bitmap, new LlmProcessor.LlmCallback() {
            @Override
            public void onSuccess(List<TransactionExtracted> transactions) {
                System.out.println("AI Result: " + transactions.toString());
                assertNotNull(transactions);
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                fail("AI Error: " + error);
                latch.countDown();
            }
        });

        latch.await(60, TimeUnit.SECONDS);
    }

    @Test
    public void testChatbot_OutOffTopic() throws InterruptedException {
        LlmProcessor processor = new LlmProcessor();
        CountDownLatch latch = new CountDownLatch(1);

        // Test câu hỏi lạc đề
        String offTopicInput = "Hôm nay thời tiết thế nào?";

        processor.processTextToJson(offTopicInput, new LlmProcessor.LlmCallback() {
            @Override
            public void onSuccess(List<TransactionExtracted> transactions) {
                // Mong đợi mảng rỗng vì lạc đề
                assertTrue("AI phải trả về [] cho câu hỏi không liên quan tài chính", transactions.isEmpty());
                System.out.println("AI từ chối trả lời lạc đề thành công.");
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                fail("Lỗi: " + error);
                latch.countDown();
            }
        });

        latch.await(20, TimeUnit.SECONDS);
    }
}
