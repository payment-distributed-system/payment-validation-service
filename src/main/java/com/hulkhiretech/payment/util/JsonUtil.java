package com.hulkhiretech.payment.util;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class JsonUtil {

    private final ObjectMapper objectMapper;

    public JsonUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String CanonicalJson(Object value) {
        try {
            JsonNode json = value instanceof String jsonString
                    ? objectMapper.readTree(jsonString)
                    : objectMapper.valueToTree(value);
            return objectMapper.writeValueAsString(json);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize value as canonical JSON", exception);
        }
    }

    public String prepareJson(String json) {
        try {
            return objectMapper.writeValueAsString(objectMapper.readTree(json));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to prepare JSON", exception);
        }
    }

    public Object prepareJsonObject(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to prepare JSON object", exception);
        }
    }
}
