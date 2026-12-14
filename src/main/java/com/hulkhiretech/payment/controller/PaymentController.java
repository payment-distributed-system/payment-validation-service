package com.hulkhiretech.payment.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.HmacSha256Service;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class PaymentController {

    private final HmacSha256Service hmacSha256Service;
    private final ObjectMapper objectMapper;

    public PaymentController(HmacSha256Service hmacSha256Service, ObjectMapper objectMapper) {
        this.hmacSha256Service = hmacSha256Service;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/v1/payments")
    public String createPayment(@RequestBody PaymentRequest request,
                                @RequestHeader("Hmac-Signature") String signature) {
        log.info("PaymentController.createPayment() called with request: {}", request);
        log.info("Using Hmac-Signature: {}", signature);

        String canonicalJson = toCanonicalJson(request);
        String generatedSignature = hmacSha256Service.generateSignature(canonicalJson, signature);
        String response = hmacSha256Service.verifySignature(generatedSignature, signature);
        return response;
    }

    private String toCanonicalJson(PaymentRequest request) {
        log.info("Converting payment request to canonical JSON: {}", request);
        JsonNode requestJson = objectMapper.valueToTree(request);
        log.info("Canonical JSON: {}", requestJson);

        try {
            return objectMapper.writeValueAsString(requestJson);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize payment request as canonical JSON", exception);
        }
    }
}
