package com.d2s.emoney.ai.chatbot;

import android.graphics.Bitmap;
import android.util.Base64;
import com.d2s.emoney.ai.models.TransactionExtracted;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class LlmProcessor {

    private static final String API_KEY = "AIzaSyCG4TEBFsi61z51s3acGOiVVO16lh9pT4A";
    // Thử dùng gemini-flash-latest trên v1beta
    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=" + API_KEY;
    
    private final OkHttpClient client;
    private final Gson gson;

    public interface LlmCallback {
        void onSuccess(List<TransactionExtracted> transactions);
        void onError(String error);
    }

    public LlmProcessor() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    public void processTextToJson(String userInputOrReceiptText, LlmCallback callback) {
        String prompt = "Bạn là trợ lý tài chính. Hãy trích xuất danh sách chi tiêu từ văn bản sau.\n" +
                "YÊU CẦU:\n" +
                "1. Trả về DUY NHẤT một mảng JSON sạch, không kèm giải thích hay markdown.\n" +
                "2. Nếu không có thông tin chi tiêu, trả về [].\n" +
                "3. Cấu trúc mỗi object: {\"amount\": số nguyên, \"category\": \"Ăn uống\"|\"Đi lại\"|\"Mua sắm\"|\"Hóa đơn\"|\"Khác\", \"note\": \"tên món\"}.\n\n" +
                "Văn bản: \"" + userInputOrReceiptText + "\"";

        try {
            JSONObject jsonBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();
            part.put("text", prompt);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            jsonBody.put("contents", contents);

            RequestBody body = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder().url(URL).post(body).build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Lỗi kết nối: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String rawResponse = response.body() != null ? response.body().string() : "";
                    if (response.isSuccessful()) {
                        try {
                            JSONObject jsonResponse = new JSONObject(rawResponse);
                            String aiText = jsonResponse.getJSONArray("candidates")
                                    .getJSONObject(0)
                                    .getJSONObject("content")
                                    .getJSONArray("parts")
                                    .getJSONObject(0)
                                    .getString("text").trim();

                            // Xử lý cắt Markdown nếu có
                            if (aiText.contains("```json")) {
                                aiText = aiText.substring(aiText.indexOf("```json") + 7);
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"));
                            } else if (aiText.contains("```")) {
                                aiText = aiText.substring(aiText.indexOf("```") + 3);
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"));
                            }
                            aiText = aiText.trim();

                            Type listType = new TypeToken<List<TransactionExtracted>>(){}.getType();
                            List<TransactionExtracted> results = gson.fromJson(aiText, listType);
                            callback.onSuccess(results != null ? results : new ArrayList<>());
                        } catch (Exception e) {
                            callback.onError("Lỗi Parse AI: " + e.getMessage() + "\nRaw: " + rawResponse);
                        }
                    } else {
                        callback.onError("Lỗi API (" + response.code() + "): " + rawResponse);
                    }
                }
            });
        } catch (Exception e) {
            callback.onError("Lỗi: " + e.getMessage());
        }
    }

    public void processImageToJson(Bitmap bitmap, LlmCallback callback) {
        String prompt = "Bạn là trợ lý tài chính. Hãy trích xuất danh sách chi tiêu từ hình ảnh hóa đơn sau.\n" +
                "YÊU CẦU:\n" +
                "1. Trả về DUY NHẤT một mảng JSON sạch, không kèm giải thích hay markdown.\n" +
                "2. Nếu không có thông tin chi tiêu, trả về [].\n" +
                "3. Cấu trúc mỗi object: {\"amount\": số nguyên, \"category\": \"Ăn uống\"|\"Đi lại\"|\"Mua sắm\"|\"Hóa đơn\"|\"Khác\", \"note\": \"tên món\"}.";

        try {
            // Convert bitmap to base64
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64Image = Base64.encodeToString(byteArray, Base64.NO_WRAP);

            JSONObject jsonBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();

            // Text part
            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);
            parts.put(textPart);

            // Image part
            JSONObject imagePart = new JSONObject();
            JSONObject inlineData = new JSONObject();
            inlineData.put("mimeType", "image/jpeg");
            inlineData.put("data", base64Image);
            imagePart.put("inlineData", inlineData);
            parts.put(imagePart);

            content.put("parts", parts);
            contents.put(content);
            jsonBody.put("contents", contents);

            RequestBody body = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder().url(URL).post(body).build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Lỗi kết nối: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String rawResponse = response.body() != null ? response.body().string() : "";
                    if (response.isSuccessful()) {
                        try {
                            JSONObject jsonResponse = new JSONObject(rawResponse);
                            String aiText = jsonResponse.getJSONArray("candidates")
                                    .getJSONObject(0)
                                    .getJSONObject("content")
                                    .getJSONArray("parts")
                                    .getJSONObject(0)
                                    .getString("text").trim();

                            // Xử lý cắt Markdown nếu có
                            if (aiText.contains("```json")) {
                                aiText = aiText.substring(aiText.indexOf("```json") + 7);
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"));
                            } else if (aiText.contains("```")) {
                                aiText = aiText.substring(aiText.indexOf("```") + 3);
                                aiText = aiText.substring(0, aiText.lastIndexOf("```"));
                            }
                            aiText = aiText.trim();

                            Type listType = new TypeToken<List<TransactionExtracted>>(){}.getType();
                            List<TransactionExtracted> results = gson.fromJson(aiText, listType);
                            callback.onSuccess(results != null ? results : new ArrayList<>());
                        } catch (Exception e) {
                            callback.onError("Lỗi Parse AI: " + e.getMessage() + "\nRaw: " + rawResponse);
                        }
                    } else {
                        callback.onError("Lỗi API (" + response.code() + "): " + rawResponse);
                    }
                }
            });
        } catch (Exception e) {
            callback.onError("Lỗi: " + e.getMessage());
        }
    }
}
