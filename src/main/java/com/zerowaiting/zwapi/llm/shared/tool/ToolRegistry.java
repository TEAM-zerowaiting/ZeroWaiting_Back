package com.zerowaiting.zwapi.llm.shared.tool;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ToolRegistry {

    private final Map<String, Tool> tools;

    public ToolRegistry(List<Tool> toolList) {
        this.tools = toolList.stream().collect(Collectors.toMap(Tool::name, t -> t));
    }

    public Tool get(String name) {
        return tools.get(name);
    }

    public List<Map<String, Object>> asGeminiTools() {
        if (tools.isEmpty()) return List.of();

        List<Map<String, Object>> declarations = tools.values().stream()
                .map(t -> Map.<String, Object>of(
                        "name", t.name(),
                        "description", t.description(),
                        "parameters", t.parametersSchema()
                ))
                .toList();
        return List.of(Map.of("functionDeclarations", declarations));
    }
}