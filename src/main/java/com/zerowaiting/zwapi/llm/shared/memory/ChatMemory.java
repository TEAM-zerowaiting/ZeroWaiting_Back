package com.zerowaiting.zwapi.llm.shared.memory;

import java.util.List;

public interface ChatMemory {

    List<ChatMessage> getHistory(String sessionId);

    void append(String sessionId, ChatMessage message);

    void clear(String sessionId);
}