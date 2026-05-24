package com.zerowaiting.zwapi.llm.shared.client;

import com.zerowaiting.zwapi.llm.shared.memory.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta";

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.model:gemini-2.5-flash-lite}") String model
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .build();
    }

    public ChatMessage generate(String systemInstruction,
                                List<ChatMessage> history,
                                List<Map<String, Object>> tools) {
        Map<String, Object> body = new HashMap<>();

        if (systemInstruction != null && !systemInstruction.isBlank()) {
            body.put("systemInstruction", Map.of(
                    "parts", List.of(Map.of("text", systemInstruction))
            ));
        }

        List<Map<String, Object>> contents = history.stream()
                .map(m -> Map.<String, Object>of("role", m.role(), "parts", m.parts()))
                .toList();
        body.put("contents", contents);

        if (tools != null && !tools.isEmpty()) {
            body.put("tools", tools);
            body.put("toolConfig", Map.of(
                    "functionCallingConfig", Map.of("mode", "AUTO")
            ));
        }

        Map<String, Object> response = restClient.post()
                .uri("/models/{model}:generateContent", model)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .body(body)
                .retrieve()
                .body(Map.class);

        return extractMessage(response);
    }

    @SuppressWarnings("unchecked")
    private ChatMessage extractMessage(Map<String, Object> response) {
        if (response == null) return ChatMessage.modelText("");

        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        if (candidates == null || candidates.isEmpty()) return ChatMessage.modelText("");

        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        if (content == null) return ChatMessage.modelText("");

        String role = (String) content.getOrDefault("role", "model");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        if (parts == null || parts.isEmpty()) return ChatMessage.modelText("");

        return new ChatMessage(role, parts);
    }
}