package com.zerowaiting.zwapi.llm.shared.embedding;

public interface EmbeddingClient {

    float[] embed(String text, TaskType taskType);
}