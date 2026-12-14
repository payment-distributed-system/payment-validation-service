package com.hulkhiretech.payment.service.impl;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.PaymentService;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    @Override
    public PaymentRequest createPayment(PaymentRequest request) {
        log.info("PaymentServiceImpl.createPayment() called with request: {}", request);    
        
        return request;
    }
}
