package com.zerowaiting.zwapi.llm.shared.memory;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RedisChatMemory implements ChatMemory {

    private static final String KEY_PREFIX = "llm:chat:";
    private static final Duration TTL = Duration.ofHours(1);
    private static final int MAX_HISTORY = 20;

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Override
    public List<ChatMessage> getHistory(String sessionId) {
        String json = redis.opsForValue().get(key(sessionId));
        if (json == null) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<ChatMessage>>() {});
        } catch (JacksonException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public void append(String sessionId, ChatMessage message) {
        List<ChatMessage> history = getHistory(sessionId);
        history.add(message);

        if (history.size() > MAX_HISTORY) {
            history = history.subList(history.size() - MAX_HISTORY, history.size());
        }

        redis.opsForValue().set(key(sessionId), objectMapper.writeValueAsString(history), TTL);
    }

    @Override
    public void clear(String sessionId) {
        redis.delete(key(sessionId));
    }

    private String key(String sessionId) {
        return KEY_PREFIX + sessionId;
    }
}