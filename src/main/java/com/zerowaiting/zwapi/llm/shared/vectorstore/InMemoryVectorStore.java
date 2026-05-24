package com.zerowaiting.zwapi.llm.shared.vectorstore;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class InMemoryVectorStore implements VectorStore {

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @Value("${vectorstore.file.path:./data/vectorstore/store-embeddings.json}")
    private String filePath;

    private final ObjectMapper objectMapper;

    public record Entry(float[] embedding, Map<String, Object> metadata) {}

    @PostConstruct
    void loadFromDisk() {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            log.info("Vector store file not found at {}. Starting empty.", path);
            return;
        }
        try {
            Map<String, Entry> loaded = objectMapper.readValue(
                    path.toFile(),
                    new TypeReference<Map<String, Entry>>() {}
            );
            entries.putAll(loaded);
            log.info("Loaded {} entries from vector store file {}", entries.size(), path);
        } catch (Exception e) {
            log.error("Failed to load vector store from {}. Starting empty.", path, e);
        }
    }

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

    @Override
    public void persist() {
        Path path = Path.of(filePath);
        try {
            Files.createDirectories(path.getParent());
            objectMapper.writeValue(path.toFile(), entries);
            log.info("Persisted {} entries to vector store file {}", entries.size(), path);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to persist vector store to " + path, e);
        }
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