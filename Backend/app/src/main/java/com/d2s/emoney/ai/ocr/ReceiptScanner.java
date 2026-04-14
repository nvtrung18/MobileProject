package com.d2s.emoney.ai.ocr;

import android.graphics.Bitmap;
import android.util.Base64;
import androidx.annotation.NonNull;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ReceiptScanner {

    private static final String API_KEY = "AIzaSyCG4TEBFsi61z51s3acGOiVVO16lh9pT4A";
    private static final String URL = "https://vision.googleapis.com/v1/images:annotate?key=" + API_KEY;
    private final OkHttpClient client;
    private final Gson gson;

    public interface OcrCallback {
        void onSuccess(String rawText);
        void onError(String errorMessage);
    }

    public ReceiptScanner() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    public void extractTextFromImage(@NonNull Bitmap bitmap, @NonNull OcrCallback callback) {
        try {
            // Convert bitmap to base64
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64Image = Base64.encodeToString(byteArray, Base64.NO_WRAP);

            // Create JSON request
            JSONObject request = new JSONObject();
            JSONArray requests = new JSONArray();
            JSONObject imageRequest = new JSONObject();
            JSONObject image = new JSONObject();
            image.put("content", base64Image);
            imageRequest.put("image", image);
            JSONArray features = new JSONArray();
            JSONObject feature = new JSONObject();
            feature.put("type", "TEXT_DETECTION");
            features.put(feature);
            imageRequest.put("features", features);
            requests.put(imageRequest);
            request.put("requests", requests);

            RequestBody body = RequestBody.create(
                    request.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request httpRequest = new Request.Builder().url(URL).post(body).build();

            client.newCall(httpRequest).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Lỗi kết nối: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String rawResponse = response.body() != null ? response.body().string() : "";
                    if (response.isSuccessful()) {
                        try {
                            JsonObject jsonResponse = gson.fromJson(rawResponse, JsonObject.class);
                            String text = jsonResponse.getAsJsonArray("responses")
                                    .get(0).getAsJsonObject()
                                    .getAsJsonObject("textAnnotations")
                                    .get(String.valueOf(0)).getAsJsonObject()
                                    .get("description").getAsString();
                            if (text == null || text.trim().isEmpty()) {
                                callback.onError("Không tìm thấy chữ nào trên hóa đơn.");
                            } else {
                                callback.onSuccess(text);
                            }
                        } catch (Exception e) {
                            callback.onError("Lỗi parse OCR: " + e.getMessage());
                        }
                    } else {
                        callback.onError("Lỗi API OCR (" + response.code() + "): " + rawResponse);
                    }
                }
            });
        } catch (Exception e) {
            callback.onError("Lỗi: " + e.getMessage());
        }
    }
}
