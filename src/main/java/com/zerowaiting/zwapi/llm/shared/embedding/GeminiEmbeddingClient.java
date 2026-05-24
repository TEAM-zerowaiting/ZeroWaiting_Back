package com.zerowaiting.zwapi.llm.shared.embedding;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GeminiEmbeddingClient implements EmbeddingClient {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta";

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiEmbeddingClient(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.embedding.model:gemini-embedding-001}") String model
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .build();
    }

    @Override
    public float[] embed(String text, TaskType taskType) {
        Map<String, Object> body = Map.of(
                "content", Map.of("parts", List.of(Map.of("text", text))),
                "taskType", taskType.name()
        );

        Map<String, Object> response = restClient.post()
                .uri("/models/{model}:embedContent", model)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .body(body)
                .retrieve()
                .body(Map.class);

        return extractEmbedding(response);
    }

    @SuppressWarnings("unchecked")
    private float[] extractEmbedding(Map<String, Object> response) {
        if (response == null) throw new IllegalStateException("Empty embedding response");
        Map<String, Object> embedding = (Map<String, Object>) response.get("embedding");
        if (embedding == null) throw new IllegalStateException("No 'embedding' field in response");
        List<Number> values = (List<Number>) embedding.get("values");
        if (values == null || values.isEmpty()) throw new IllegalStateException("Empty embedding values");

        float[] result = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i).floatValue();
        }
        return result;
    }
}