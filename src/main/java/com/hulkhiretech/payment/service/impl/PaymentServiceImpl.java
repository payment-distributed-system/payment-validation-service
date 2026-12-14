package com.hulkhiretech.payment.service.impl;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Override
    public String createPayment(String request) {
        return request;
    }
}
