package com.hulkhiretech.payment.stripe;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
public class StripeRequest {

    private String cancelUrl;
    private String successUrl;
    private List<LineItem> lineItems;

    @Data
    public static class LineItem {
        private Integer quantity;
        private String currency;
        private String productName;
        private Integer unitAmount;
    }
}
