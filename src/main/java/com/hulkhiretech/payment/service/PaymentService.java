package com.hulkhiretech.payment.service;

import com.hulkhiretech.payment.pojo.PaymentRequest;

public interface PaymentService {

    PaymentRequest createPayment(PaymentRequest request);
}
