package com.hulkhiretech.payment.service;

public interface HmacSha256Service {

    String generateSignature(String jsonRequest, String signature);
    String verifySignature(String generatedSignature, String signature);
}
