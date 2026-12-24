package com.hulkhiretech.payment.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.pojo.PaymentResponse;
import com.hulkhiretech.payment.service.PaymentService;

import jakarta.validation.Valid;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class PaymentController {

    private PaymentService PaymentService;

    public PaymentController(PaymentService paymentService) {
        this.PaymentService = paymentService;
    }

    @PostMapping("/v1/payments")
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request,
                                @RequestHeader("Hmac-Signature") String signature) {
        log.info("PaymentController.createPayment() called with request: {}", request);
        PaymentResponse response=PaymentService.createPayment(request);

        return response;
    }
}
