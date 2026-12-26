package com.hulkhiretech.payment.client;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.http.HttpServiceEngine;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@CircuitBreaker(name = "payment-validation-service", fallbackMethod = "fallbackProcessPayment")
public class StripeClient {

    private final HttpServiceEngine httpServiceEngine;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        log.info("Sending HTTP request through the Stripe client");

        return httpServiceEngine.makeHttpCall(request);
    }

    public ResponseEntity<String> fallbackProcessPayment(
            HttpRequest httpRequest, Throwable t) {
        // Handle fallback logic here
        log.error("Fallback method called due to: {}", t.getMessage(), t);
       
        // if t is instance of PaymentValidationException, rethrow it with typecast
        if (t instanceof ValidationException pve) {
            log.error("Rethrowing PaymentValidationException from fallback: {}", pve.getMessage(), pve);
            throw pve;
        }
       
        log.error("Returning fallback error response for HTTP call to URL: {}", httpRequest.getUrl());
        throw new ValidationException(
                ErrorCodeEnum.UNABLE_TO_CONNECT_TO_STRIPE_PROVIDER.getErrorCode(),
                ErrorCodeEnum.UNABLE_TO_CONNECT_TO_STRIPE_PROVIDER.getErrorMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
