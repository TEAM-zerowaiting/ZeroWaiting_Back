package com.zerowaiting.zwapi.llm.shared.tool;

import java.util.Map;

public interface Tool {

    String name();

    String description();

    Map<String, Object> parametersSchema();

    Map<String, Object> execute(Map<String, Object> args);
}