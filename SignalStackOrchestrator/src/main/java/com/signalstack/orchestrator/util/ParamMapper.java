package com.signalstack.orchestrator.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.Map;


public class ParamMapper {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, String>> TYPE_REF = new TypeReference<>() {};
    
    private ParamMapper() {}   
    public static Map<String, String> parseParamsJson(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return OBJECT_MAPPER.readValue(json, TYPE_REF);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON: " + json, e);
        }
    }

}
