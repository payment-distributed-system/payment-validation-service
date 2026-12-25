package com.hulkhiretech.payment.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.hulkhiretech.payment.client.StripeClient;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.pojo.PaymentResponse;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.service.ValidatorCache;
import com.hulkhiretech.payment.service.impl.helper.CheckoutSessionHelper;
import com.hulkhiretech.payment.service.impl.validator.ValidatorRuleEnum;
import com.hulkhiretech.payment.stripe.StripeCheckoutSession;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceImplTest {

    
    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private ValidatorCache validatorCache;

    @Mock
    private CheckoutSessionHelper checkoutSessionHelper;

    @Mock
    private StripeClient stripeClient;

    @Mock
    private BusinessValidator businessValidator;

    @Mock
    private PaymentRequest paymentRequest;

    @Mock
    private HttpRequest httpRequest;

    @Mock
    private StripeCheckoutSession stripeCheckoutSession;

    @InjectMocks
    private PaymentServiceImpl paymentService;


    @Test
    void createPayment_success() {

        // Arrange

        // 1. Get validator rule name
        String validatorName = ValidatorRuleEnum.values()[0].name();

        Class<? extends BusinessValidator> validatorClass =
                ValidatorRuleEnum.getValidatorClass(validatorName);

        // 2. Mock validator cache
        when(validatorCache.getValidatorRules())
                .thenReturn(List.of(validatorName));

        // 3. Mock application context
        org.mockito.Mockito.doReturn(businessValidator)
                .when(applicationContext).getBean(validatorClass);

        // 4. Mock checkout request preparation
        when(checkoutSessionHelper.prepareRequest(paymentRequest))
                .thenReturn(httpRequest);

        // 5. Mock Stripe API response
        ResponseEntity<String> httpResponse =
                new ResponseEntity<>("Stripe Response", HttpStatus.OK);

        when(stripeClient.makeHttpCall(httpRequest))
                .thenReturn(httpResponse);

        // 6. Mock Stripe response processing
        when(checkoutSessionHelper.processResponse(httpResponse))
                .thenReturn(stripeCheckoutSession);

        // 7. Mock Stripe checkout session values
        when(stripeCheckoutSession.getProviderReference())
                .thenReturn("stripe-payment-123");

        when(stripeCheckoutSession.getHostedPageUrl())
                .thenReturn("https://checkout.stripe.com/test");


        // Act

        PaymentResponse actualResponse =
                paymentService.createPayment(paymentRequest);


        // Assert

        assertNotNull(actualResponse);

        assertEquals(
                "stripe-payment-123",
                actualResponse.getId()
        );

        assertEquals(
                "https://checkout.stripe.com/test",
                actualResponse.getHostedPageUrl()
        );


        // Verify interactions

        verify(validatorCache, times(1))
                .getValidatorRules();

        verify(applicationContext, times(1))
                .getBean(validatorClass);

        verify(businessValidator, times(1))
                .validate(paymentRequest);

        verify(checkoutSessionHelper, times(1))
                .prepareRequest(paymentRequest);

        verify(stripeClient, times(1))
                .makeHttpCall(httpRequest);

        verify(checkoutSessionHelper, times(1))
                .processResponse(httpResponse);
    }
}
