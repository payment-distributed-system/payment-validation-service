package com.hulkhiretech.payment.client;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.http.HttpServiceEngine;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripeClient {

    private final HttpServiceEngine httpServiceEngine;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        log.info("Sending HTTP request through the Stripe client");

        return httpServiceEngine.makeHttpCall(request);
    }
}
