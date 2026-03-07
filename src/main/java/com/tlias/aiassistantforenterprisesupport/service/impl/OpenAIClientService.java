package com.tlias.aiassistantforenterprisesupport.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tlias.aiassistantforenterprisesupport.service.AIClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.Map;

@Service
public class OpenAIClientService implements AIClientService {

    private final WebClient webClient;
    private final String model;
    // 1. 引入 ObjectMapper 用於解析 JSON
    private final ObjectMapper objectMapper;

    public OpenAIClientService(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.model:gpt-4o-mini}") String model,
            ObjectMapper objectMapper) { // Spring 會自動注入這個工具

        this.objectMapper = objectMapper;
        this.model = model;

        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(30));

        this.webClient = WebClient.builder()
                .baseUrl("https://api.openai.com/v1/chat/completions")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    @Override
    public String generateSuggestion(String content) {
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", new Object[]{
                            Map.of("role", "system", "content", "You are a helpful enterprise support assistant. Answer concisely."),
                            Map.of("role", "user", "content", content)
                    }
            );

            // 2. 獲取原始 JSON 字符串
            String rawJson = webClient.post()
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // 🔍 調試用：你可以保留這行，看看 AI 到底回了什麼
            // System.out.println("DEBUG Raw JSON: " + rawJson);

            // 3. ✨ 關鍵修改：解析 JSON 提取內容 ✨
            // 我們要找的路徑是: choices[0] -> message -> content
            JsonNode rootNode = objectMapper.readTree(rawJson);

            // 安全獲取節點（防止空指針）
            JsonNode choices = rootNode.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).path("message");
                String aiContent = message.path("content").asText();

                // 返回乾淨的 AI 回覆文本
                return aiContent;
            }

            return "Error: AI response format was unexpected.";

        } catch (Exception e) {
            System.err.println("❌ OpenAI 調用嚴重錯誤：");
            e.printStackTrace();
            // 如果解析失敗或網絡失敗，返回這句
            return "AI service is temporarily unavailable. Error: " + e.getMessage();
        }
    }
}

