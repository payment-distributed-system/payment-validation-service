package com.hulkhiretech.payment.service;

import com.hulkhiretech.payment.pojo.PaymentRequest;

public interface BusinessValidator {

    void validate(PaymentRequest request);

}
