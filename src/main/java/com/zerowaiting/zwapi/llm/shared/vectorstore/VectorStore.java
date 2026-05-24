package com.zerowaiting.zwapi.llm.shared.vectorstore;

import java.util.List;
import java.util.Map;

public interface VectorStore {

    void upsert(String id, float[] embedding, Map<String, Object> metadata);

    List<SearchResult> search(float[] queryEmbedding, int topK);

    void clear();

    int size();

    /**
     * 디스크/외부 저장소에 현재 상태를 저장.
     * 구현체가 영속화를 지원하지 않으면 no-op.
     */
    default void persist() {}
}