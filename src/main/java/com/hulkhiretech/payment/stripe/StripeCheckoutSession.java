package com.hulkhiretech.payment.stripe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StripeCheckoutSession {

    private String providerReference;
    private String hostedPageUrl;
}
