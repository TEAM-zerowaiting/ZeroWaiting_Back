package com.zerowaiting.zwapi.llm.shared.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ChatMessage(String role, List<Map<String, Object>> parts) {

    public static ChatMessage userText(String text) {
        return new ChatMessage("user", List.of(Map.of("text", text)));
    }

    public static ChatMessage modelText(String text) {
        return new ChatMessage("model", List.of(Map.of("text", text)));
    }

    public static ChatMessage modelFunctionCall(String name, Map<String, Object> args) {
        Map<String, Object> call = new LinkedHashMap<>();
        call.put("name", name);
        call.put("args", args == null ? Map.of() : args);
        return new ChatMessage("model", List.of(Map.of("functionCall", call)));
    }

    public static ChatMessage functionResponse(String name, Map<String, Object> result) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("name", name);
        resp.put("response", result == null ? Map.of() : result);
        return new ChatMessage("function", List.of(Map.of("functionResponse", resp)));
    }

    public boolean isFunctionCall() {
        return parts != null && !parts.isEmpty() && parts.get(0).containsKey("functionCall");
    }

    @SuppressWarnings("unchecked")
    public String functionCallName() {
        if (!isFunctionCall()) return null;
        Map<String, Object> call = (Map<String, Object>) parts.get(0).get("functionCall");
        return (String) call.get("name");
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> functionCallArgs() {
        if (!isFunctionCall()) return Map.of();
        Map<String, Object> call = (Map<String, Object>) parts.get(0).get("functionCall");
        Object args = call.get("args");
        return args == null ? Map.of() : (Map<String, Object>) args;
    }

    public String firstText() {
        if (parts == null || parts.isEmpty()) return "";
        Object text = parts.get(0).get("text");
        return text == null ? "" : (String) text;
    }
}