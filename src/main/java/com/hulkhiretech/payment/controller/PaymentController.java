package com.hulkhiretech.payment.controller;

import com.hulkhiretech.payment.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/v1/payments")
    public String createPayment(@RequestBody String request) {
        log.info("Received payment creation request ({} characters)", request.length());
        
        String response=paymentService.createPayment(request);
        return response;
    }
}
