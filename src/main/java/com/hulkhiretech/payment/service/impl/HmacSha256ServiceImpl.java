package com.hulkhiretech.payment.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.service.HmacSha256Service;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class HmacSha256ServiceImpl implements HmacSha256Service {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private final String secretKey="merchant-secret-key";
    private final JsonUtil jsonUtil;


    //create a method to verify the generated signature with the signature sent in the request header
    @Override
    public String verifySignature(Object jsonRequest, String requestSignature) {
        log.info("jsonRequest: {}", jsonRequest);
        log.info("incomngSignature: {}", requestSignature);

        if (jsonRequest == null || jsonRequest.toString().isBlank()) {
            throw new RuntimeException("JSON request body must not be null or empty");
        }

        if (requestSignature == null || requestSignature.isBlank()) {
            throw new RuntimeException("Request signature must not be null or empty");
        }

        String canonicalJson = jsonUtil.CanonicalJson(jsonRequest);
        log.info("Canonical JSON: {}", canonicalJson);


        String generatedSignature = generateSignature(canonicalJson, requestSignature);
        
         if(generatedSignature.equals(requestSignature)) {
            log.info("Hmac-Signature is valid");
             return "Hmac Signature is valid";
         } else {
             log.info("Hmac-Signature is invalid");
             return "Hmac Signature is invalid";
         }
    }

    public String generateSignature(String jsonRequest, String signature) {
        log.info("Generating HMAC-SHA256 signature for JSON request: {}", jsonRequest);
        log.info("Using signature: {}", signature);
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            byte[] generatedSignature = mac.doFinal(jsonRequest.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(generatedSignature);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to generate HMAC-SHA256 signature", exception);
        }
    }
}
