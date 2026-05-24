package com.zerowaiting.zwapi.llm.shared.vectorstore;

import java.util.List;
import java.util.Map;

public interface VectorStore {

    void upsert(String id, float[] embedding, Map<String, Object> metadata);

    List<SearchResult> search(float[] queryEmbedding, int topK);

    void clear();

    int size();
}