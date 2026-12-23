package com.hulkhiretech.payment.util;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;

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
            throw new ValidationException(
                    ErrorCodeEnum.CANONICAL_JSON_SERIALIZATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.CANONICAL_JSON_SERIALIZATION_FAILED.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    exception);
        }
    }

    public String prepareJson(String json) {
        try {
            return objectMapper.writeValueAsString(objectMapper.readTree(json));
        } catch (JsonProcessingException exception) {
            throw new ValidationException(
                    ErrorCodeEnum.JSON_PREPARATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.JSON_PREPARATION_FAILED.getErrorMessage(),
                    HttpStatus.BAD_REQUEST,
                    exception);
        }
    }

    public Object prepareJsonObject(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (JsonProcessingException exception) {
            throw new ValidationException(
                    ErrorCodeEnum.JSON_OBJECT_PREPARATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.JSON_OBJECT_PREPARATION_FAILED.getErrorMessage(),
                    HttpStatus.BAD_REQUEST,
                    exception);
        }
    }

    public String convertObjectToJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new ValidationException(
                    ErrorCodeEnum.CANONICAL_JSON_SERIALIZATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.CANONICAL_JSON_SERIALIZATION_FAILED.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    exception);
        }
    }

    public <T> T convertJsonToObject(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException | IllegalArgumentException exception) {
            throw new ValidationException(
                    ErrorCodeEnum.JSON_OBJECT_PREPARATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.JSON_OBJECT_PREPARATION_FAILED.getErrorMessage(),
                    HttpStatus.BAD_REQUEST,
                    exception);
        }
    }
}
