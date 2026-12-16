package com.hulkhiretech.payment.service.impl;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.service.PaymentService;
import com.hulkhiretech.payment.service.impl.validator.ValidatorCheck1;
import com.hulkhiretech.payment.service.impl.validator.ValidatorCheck2;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;

    public PaymentServiceImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }


    @Override
    public String createPayment(PaymentRequest paymentDetails) {
        log.info("PaymentServiceImpl.createPayment() called with request: {}", paymentDetails);    

    List<Class<? extends BusinessValidator>> validators = List.of(ValidatorCheck1.class, ValidatorCheck2.class);
        
        validators.forEach(validator -> {
            BusinessValidator bean = applicationContext.getBean(validator);
            log.info("Running validator: {} - Bean reference: {}", validator.getSimpleName(), bean);
            bean.validate(paymentDetails);
        });

    

        
        return "All Validations passed";
    }
}
