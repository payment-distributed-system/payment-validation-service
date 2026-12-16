package com.hulkhiretech.payment.service;

import com.hulkhiretech.payment.pojo.PaymentRequest;

public interface PaymentService {

    String createPayment(PaymentRequest request);
}
