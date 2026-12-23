package com.hulkhiretech.payment.service.impl.helper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.Constant;
import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.http.HttpRequest;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.stripe.StripeCheckoutSession;
import com.hulkhiretech.payment.stripe.StripeErrorResponse;
import com.hulkhiretech.payment.stripe.StripeRequest;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckoutSessionHelper {

        @Value("${stripe.url}")
        private String stripeUrl;

        private final JsonUtil jsonUtil;

        public HttpRequest prepareRequest(PaymentRequest paymentDetails) {
                log.info("CheckoutSessionHelper: Preparing HTTP request for checkout session creation with request: {}", paymentDetails);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                StripeRequest stripeRequest = new StripeRequest();
                stripeRequest.setCancelUrl(paymentDetails.getPayment().getCancelUrl());
                stripeRequest.setSuccessUrl(paymentDetails.getPayment().getSuccessUrl());

                List<StripeRequest.LineItem> stripeLineItems = new ArrayList<>();
                for (PaymentRequest.LineItem paymentLineItem : paymentDetails.getPayment().getLineItems()) {
                        StripeRequest.LineItem stripeLineItem = new StripeRequest.LineItem();
                        stripeLineItem.setQuantity(paymentLineItem.getQuantity());
                        stripeLineItem.setCurrency(paymentLineItem.getCurrency());
                        stripeLineItem.setProductName(paymentLineItem.getProductName());
                        stripeLineItem.setUnitAmount(paymentLineItem.getUnitAmount());
                        stripeLineItems.add(stripeLineItem);
                }
                stripeRequest.setLineItems(stripeLineItems);

                HttpRequest httpRequest = new HttpRequest();
                httpRequest.setUrl(stripeUrl);
                httpRequest.setMethod(HttpMethod.POST);
                httpRequest.setHeaders(headers);
                httpRequest.setBody(stripeRequest);
                log.info("CheckoutSessionHelper: HTTP request prepared: {}", httpRequest);
                return httpRequest;
        }

        public StripeCheckoutSession processResponse(ResponseEntity<String> httpResponse) {
                log.info("CheckoutSessionHelper: Processing HTTP response for checkout session creation: {}", httpResponse);

                // if its 2xx success
                if (httpResponse.getStatusCode().is2xxSuccessful()) {
                        log.info("CheckoutSessionHelper: Successful response received from Stripe");
                        log.info("CheckoutSessionHelper: Response - {}", httpResponse.getBody());

                        StripeCheckoutSession stripeCheckoutSession = jsonUtil
                                        .convertJsonToObject(httpResponse.getBody(), StripeCheckoutSession.class);

                        if (stripeCheckoutSession != null
                                        && stripeCheckoutSession.getProviderReference() != null
                                        && !stripeCheckoutSession.getProviderReference().isEmpty()
                                        && stripeCheckoutSession.getHostedPageUrl() != null
                                        && !stripeCheckoutSession.getHostedPageUrl().isEmpty()) {
                                log.info("CheckoutSessionHelper: Valid StripeCheckoutSession object created with provider reference: {}, hosted page url: {}",
                                                stripeCheckoutSession.getProviderReference(), stripeCheckoutSession.getHostedPageUrl());
                                return stripeCheckoutSession;
                        } else {
                                log.error("CheckoutSessionHelper: Invalid StripeCheckoutSession object created with provider reference: {}, hosted page url: {}",
                                                stripeCheckoutSession.getProviderReference(), stripeCheckoutSession.getHostedPageUrl());
                                throw new ValidationException(
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                                HttpStatus.BAD_GATEWAY);
                        }
                }
                // if its 4xx or 5xx error
                if (httpResponse.getStatusCode().is4xxClientError()
                                || httpResponse.getStatusCode().is5xxServerError()) {
                        log.info("Stripe response for the 4xx or 5xx error: {}", httpResponse.getBody());

                        StripeErrorResponse stripeErrorResponse = jsonUtil.convertJsonToObject(httpResponse.getBody(),
                                        StripeErrorResponse.class);

                        log.error("CheckoutSessionHelper: Stripe checkout session request failed with status: {}, response body: {}",
                                        httpResponse.getStatusCode(), httpResponse.getBody());

                        throw new ValidationException(
                                        stripeErrorResponse.getErrorCode(),
                                        prepareErrorMessage(stripeErrorResponse),
                                        (HttpStatus) httpResponse.getStatusCode());
                }

                log.error("Stripe checkout session request failed with status: {}, response body: {}",
                                httpResponse.getStatusCode(), httpResponse.getBody());
                throw new ValidationException(
                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorCode(),
                                ErrorCodeEnum.INVALID_CHECKOUT_SESSION_RESPONSE.getErrorMessage(),
                                HttpStatus.BAD_GATEWAY);

        }

        public String prepareErrorMessage(StripeErrorResponse response) {
                if (response.getErrorCode().equals(Constant.STRIPE_ERROR_CODE_UNABLE_TO_PROCESS)) {
                        return Constant.STRIPE_ERROR_STATIC_ERROR_RESPONSE;
                }
                return response.getErrorMessage();
        }
}
