package com.zerowaiting.zwapi.llm.recommendation.tools;

import com.zerowaiting.zwapi.llm.shared.embedding.EmbeddingClient;
import com.zerowaiting.zwapi.llm.shared.embedding.TaskType;
import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import com.zerowaiting.zwapi.llm.shared.vectorstore.SearchResult;
import com.zerowaiting.zwapi.llm.shared.vectorstore.VectorStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendStoresByVibeTool implements Tool {

    private static final int TOP_K = 5;

    private final EmbeddingClient embeddingClient;
    private final VectorStore vectorStore;

    @Override
    public String name() {
        return "recommendStoresByVibe";
    }

    @Override
    public String description() {
        return "사용자의 상황·분위기·감성 요구사항으로 식당을 추천합니다. " +
               "예: '비 오는 날 혼밥하기 좋은 곳', '소개팅에 좋은 조용하고 조명 어두운 곳', " +
               "'회식하기 좋은 넓은 곳'. 의미 기반 유사도 검색으로 가장 적합한 가게 5개를 반환합니다.";
    }

    @Override
    public Map<String, Object> parametersSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "query", Map.of(
                                "type", "string",
                                "description", "사용자의 상황·분위기 설명을 자연어로 풀어쓴 검색 쿼리. " +
                                              "사용자의 원래 요청을 그대로 또는 살짝 정리해서 전달."
                        )
                ),
                "required", List.of("query")
        );
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> args) {
        String query = String.valueOf(args.get("query"));

        if (vectorStore.size() == 0) {
            return Map.of(
                    "status", "NOT_INDEXED",
                    "message", "추천 인덱스가 비어있습니다. 관리자가 /api/admin/llm/reindex로 인덱싱을 실행해야 합니다."
            );
        }

        float[] queryEmbedding;
        try {
            queryEmbedding = embeddingClient.embed(query, TaskType.RETRIEVAL_QUERY);
        } catch (Exception e) {
            log.error("Embedding failed for query='{}'", query, e);
            return Map.of(
                    "status", "EMBED_FAILED",
                    "message", "추천 검색 중 임시 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."
            );
        }

        List<SearchResult> results = vectorStore.search(queryEmbedding, TOP_K);

        List<Map<String, Object>> recommendations = results.stream()
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("score", Math.round(r.score() * 1000) / 1000.0);
                    m.putAll(r.metadata());
                    return m;
                })
                .toList();

        return Map.of(
                "status", "OK",
                "query", query,
                "count", recommendations.size(),
                "recommendations", recommendations
        );
    }
}