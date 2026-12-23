package com.hulkhiretech.payment.service;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.pojo.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(PaymentRequest request);
}
