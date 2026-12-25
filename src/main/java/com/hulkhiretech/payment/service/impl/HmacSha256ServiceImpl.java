package com.hulkhiretech.payment.service.impl;

import static com.hulkhiretech.payment.constant.Constant.HMAC_SHA256;
import static com.hulkhiretech.payment.constant.Constant.MERCHANT_SECRET_KEY;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.service.HmacSha256Service;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class HmacSha256ServiceImpl implements HmacSha256Service {

    private final JsonUtil jsonUtil;


    //create a method to verify the generated signature with the signature sent in the request header
    @Override
    public String verifySignature(Object jsonRequest, String requestSignature) {
        log.info("jsonRequest: {}", jsonRequest);
        log.info("incomngSignature: {}", requestSignature);

        if (jsonRequest == null || jsonRequest.toString().isBlank()) {
            throw new ValidationException(
                    ErrorCodeEnum.EMPTY_JSON_REQUEST_BODY.getErrorCode(),
                    ErrorCodeEnum.EMPTY_JSON_REQUEST_BODY.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }

        if (requestSignature == null || requestSignature.isBlank()) {
            throw new ValidationException(
                    ErrorCodeEnum.EMPTY_REQUEST_SIGNATURE.getErrorCode(),
                    ErrorCodeEnum.EMPTY_REQUEST_SIGNATURE.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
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
            mac.init(new SecretKeySpec(MERCHANT_SECRET_KEY.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            byte[] generatedSignature = mac.doFinal(jsonRequest.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(generatedSignature);
        } catch (GeneralSecurityException exception) {
            throw new ValidationException(
                    ErrorCodeEnum.HMAC_GENERATION_FAILED.getErrorCode(),
                    ErrorCodeEnum.HMAC_GENERATION_FAILED.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    exception);
        }
    }
}
