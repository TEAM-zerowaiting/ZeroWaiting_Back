package com.zerowaiting.zwapi.llm.shared.vectorstore;

import java.util.Map;

public record SearchResult(String id, double score, Map<String, Object> metadata) {}