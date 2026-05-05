package com.termux.app.chat;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ChatManager {

    private static final String PREFS_NAME = "opencode_settings";
    private static final String KEY_API_URL = "api_url";
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_MODEL_NAME = "model_name";
    private static final String KEY_MAX_TOKENS = "max_tokens";
    private static final String KEY_TEMPERATURE = "temperature";

    private static final String DEFAULT_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String DEFAULT_MODEL = "gpt-4";
    private static final int DEFAULT_MAX_TOKENS = 4096;
    private static final float DEFAULT_TEMPERATURE = 0.7f;

    private final Context context;
    private final Handler mainHandler;

    public ChatManager(Context context) {
        this.context = context;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void sendMessage(String userMessage, ChatCallback callback) {
        new Thread(() -> {
            try {
                SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                String apiUrl = prefs.getString(KEY_API_URL, DEFAULT_API_URL);
                String apiKey = prefs.getString(KEY_API_KEY, "");
                String modelName = prefs.getString(KEY_MODEL_NAME, DEFAULT_MODEL);
                int maxTokens = prefs.getInt(KEY_MAX_TOKENS, DEFAULT_MAX_TOKENS);
                float temperature = prefs.getFloat(KEY_TEMPERATURE, DEFAULT_TEMPERATURE);

                // Build request JSON
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", modelName);
                requestBody.put("max_tokens", maxTokens);
                requestBody.put("temperature", temperature);

                JSONArray messagesArray = new JSONArray();
                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userMessage);
                messagesArray.put(userMsg);
                requestBody.put("messages", messagesArray);

                // Make HTTP request
                URL url = new URL(apiUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");

                if (apiKey != null && !apiKey.isEmpty()) {
                    connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                }

                connection.setDoOutput(true);
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(60000);

                // Write request body
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                // Read response
                int responseCode = connection.getResponseCode();
                String responseStr;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder responseBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        responseBuilder.append(line);
                    }
                    reader.close();
                    responseStr = responseBuilder.toString();

                    // Parse the response JSON
                    JSONObject responseJson = new JSONObject(responseStr);
                    JSONArray choices = responseJson.getJSONArray("choices");
                    if (choices.length() > 0) {
                        JSONObject firstChoice = choices.getJSONObject(0);
                        JSONObject messageObj = firstChoice.getJSONObject("message");
                        String assistantContent = messageObj.getString("content");

                        mainHandler.post(() -> callback.onResponse(assistantContent));
                    } else {
                        mainHandler.post(() -> callback.onError("Empty response from API"));
                    }
                } else {
                    BufferedReader errorReader = new BufferedReader(
                            new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                    StringBuilder errorBuilder = new StringBuilder();
                    String errorLine;
                    while ((errorLine = errorReader.readLine()) != null) {
                        errorBuilder.append(errorLine);
                    }
                    errorReader.close();
                    String errorMsg = errorBuilder.toString();
                    mainHandler.post(() -> callback.onError("HTTP " + responseCode + ": " + errorMsg));
                }

                connection.disconnect();

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        }).start();
    }
}
