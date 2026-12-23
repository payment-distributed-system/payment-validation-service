package com.hulkhiretech.payment.http;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payment.stripe.StripeRequest;

import lombok.Data;

@Component
@Data
public class HttpRequest {

    private String url;
    private HttpMethod method;
    private HttpHeaders headers;
    private StripeRequest body;
}
