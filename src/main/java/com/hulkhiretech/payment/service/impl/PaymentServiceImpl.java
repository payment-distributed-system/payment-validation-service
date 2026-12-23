package com.hulkhiretech.payment.service.impl;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.client.StripeClient;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.pojo.PaymentResponse;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.service.PaymentService;
import com.hulkhiretech.payment.service.ValidatorCache;
import com.hulkhiretech.payment.service.impl.helper.CheckoutSessionHelper;
import com.hulkhiretech.payment.service.impl.validator.ValidatorRuleEnum;
import com.hulkhiretech.payment.stripe.StripeCheckoutSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;
    private final ValidatorCache validatorCache;
    private final CheckoutSessionHelper checkoutSessionHelper;
    private final StripeClient stripeClient;


    @Override
    public PaymentResponse createPayment(PaymentRequest paymentDetails) {
        log.info("PaymentServiceImpl.createPayment() called with request: {}", paymentDetails);
        List<String> rules=validatorCache.getValidatorRules();  
        
        log.info("Validator rules to be executed: {}", rules);

        rules.forEach(validatorName -> {
            Class<? extends BusinessValidator> validatorClass =
                    ValidatorRuleEnum.getValidatorClass(validatorName);
            BusinessValidator bean = applicationContext.getBean(validatorClass);
            log.info("Running validator: {} - Bean reference: {}", validatorName, bean);
            bean.validate(paymentDetails);
        });

        log.info("All validations passed for payment request: {}", paymentDetails);

        HttpRequest httpRequest = checkoutSessionHelper.prepareRequest(paymentDetails);

        ResponseEntity<String> httpResponse = stripeClient.makeHttpCall(httpRequest);
        log.info("Received HTTP response from Stripe: {}", httpResponse.getBody());

        StripeCheckoutSession response = checkoutSessionHelper.processResponse(httpResponse);
        log.info("Processed Stripe checkout session response: {}", response);

        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setId(response.getProviderReference());
        paymentResponse.setHostedPageUrl(response.getHostedPageUrl());

        return paymentResponse;
    }
}
