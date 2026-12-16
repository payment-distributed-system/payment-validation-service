package com.hulkhiretech.payment.service.impl.validator;

import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.BusinessValidator;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service("CHECK1")
public class ValidatorCheck1 implements BusinessValidator {

    @Override
    public void validate(PaymentRequest request) {
        log.info("ValidatorCheck1.validate() called");
    }

}
