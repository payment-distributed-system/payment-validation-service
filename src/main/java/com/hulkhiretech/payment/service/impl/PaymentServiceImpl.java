package com.hulkhiretech.payment.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.service.PaymentService;
import com.hulkhiretech.payment.service.impl.validator.ValidatorRuleEnum;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;

    @Value("${validator-rules}")
    List<String> validatorRules;

    public PaymentServiceImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }


    @Override
    public String createPayment(PaymentRequest paymentDetails) {
        log.info("PaymentServiceImpl.createPayment() called with request: {}", paymentDetails);    

        validatorRules.forEach(validatorName -> {
            Class<? extends BusinessValidator> validatorClass =
                    ValidatorRuleEnum.getValidatorClass(validatorName);
            BusinessValidator bean = applicationContext.getBean(validatorClass);
            log.info("Running validator: {} - Bean reference: {}", validatorName, bean);
            bean.validate(paymentDetails);
        });

    

        
        return "All Validations passed";
    }
}
