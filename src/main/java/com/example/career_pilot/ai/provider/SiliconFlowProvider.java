package com.example.career_pilot.ai.provider;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("siliconFlowProvider")
public class SiliconFlowProvider implements AiProvider {

  @Value("${siliconflow.api-key:}")
  private String apiKey;

  @Value("${siliconflow.model:Pro/deepseek-ai/DeepSeek-V3.2}")
  private String model;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  public String generate(String systemPrompt, String userPrompt) {
    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalStateException("未配置硅基流动 API Key");
    }
    String sp = systemPrompt == null ? "" : systemPrompt;
    String up = userPrompt == null ? "" : userPrompt;
    try {
      Map<String, Object> payload = Map.of(
          "model", model,
          "messages", List.of(
              Map.of("role", "system", "content", sp),
              Map.of("role", "user", "content", up)));
      String body = objectMapper.writeValueAsString(payload);

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create("https://api.siliconflow.cn/v1/chat/completions"))
          .header("Authorization", "Bearer " + apiKey)
          .header("Content-Type", "application/json")
          .timeout(Duration.ofSeconds(30))
          .POST(HttpRequest.BodyPublishers.ofString(body))
          .build();

      HttpClient client = HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(5))
          .build();
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() != 200) {
        throw new IllegalStateException("HTTP " + response.statusCode() + ": " + response.body());
      }
      JsonNode root = objectMapper.readTree(response.body());
      return root.path("choices").get(0).path("message").path("content").asText();
    } catch (Exception e) {
      throw new IllegalStateException("硅基流动调用失败: " + e.getMessage(), e);
    }
  }
}
