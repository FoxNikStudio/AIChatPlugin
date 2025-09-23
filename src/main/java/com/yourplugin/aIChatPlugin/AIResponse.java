package com.yourplugin.aIChatPlugin;

import org.bukkit.entity.Player;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class AIResponse {
    private final ConfigManager configManager;

    public AIResponse(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public String getResponse(String question, Player player) {
        try {
            String apiUrl = configManager.getApiUrl();
            String apiKey = configManager.getApiKey();

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);

            // Формируем запрос с помощью Gson
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", configManager.getModel());
            requestBody.addProperty("prompt", "Игрок " + player.getName() + " спрашивает: " + question);
            requestBody.addProperty("max_tokens", configManager.getMaxTokens());
            requestBody.addProperty("temperature", configManager.getTemperature());

            // Отправляем запрос
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Читаем ответ
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }

                // Парсим ответ с помощью Gson
                JsonObject jsonResponse = JsonParser.parseString(response.toString()).getAsJsonObject();
                JsonArray choices = jsonResponse.getAsJsonArray("choices");

                if (choices.size() > 0) {
                    JsonObject firstChoice = choices.get(0).getAsJsonObject();
                    return firstChoice.get("text").getAsString().trim();
                } else {
                    return "ИИ не дал ответа на ваш вопрос";
                }
            }
        } catch (Exception e) {
            return "Ошибка при обращении к ИИ: " + e.getMessage();
        }
    }
}