package com.zerowaiting.zwapi.llm.shared.vectorstore;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryVectorStore implements VectorStore {

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    private record Entry(float[] embedding, Map<String, Object> metadata) {}

    @Override
    public void upsert(String id, float[] embedding, Map<String, Object> metadata) {
        entries.put(id, new Entry(embedding, metadata));
    }

    @Override
    public List<SearchResult> search(float[] queryEmbedding, int topK) {
        return entries.entrySet().stream()
                .map(e -> new SearchResult(
                        e.getKey(),
                        cosineSimilarity(e.getValue().embedding(), queryEmbedding),
                        e.getValue().metadata()
                ))
                .sorted(Comparator.comparingDouble(SearchResult::score).reversed())
                .limit(topK)
                .toList();
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public int size() {
        return entries.size();
    }

    private static double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Vector dimension mismatch: " + a.length + " vs " + b.length);
        }
        double dot = 0;
        double normA = 0;
        double normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        double denominator = Math.sqrt(normA) * Math.sqrt(normB);
        return denominator == 0 ? 0 : dot / denominator;
    }
}