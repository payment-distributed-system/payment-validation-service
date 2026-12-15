package com.hulkhiretech.payment.service;

public interface HmacSha256Service {

    String verifySignature(Object requestBody, String signature);
}
