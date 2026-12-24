package com.hulkhiretech.payment.pojo;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.hulkhiretech.payment.validation.ValidPaymentTotal;

import lombok.Data;

@Data
public class PaymentRequest {

    @Valid
    @NotNull(message = "user must not be null")
    private User user;

    @Valid
    @ValidPaymentTotal
    @NotNull(message = "payment must not be null")
    private Payment payment;

    @Data
    public static class User {
        @NotBlank(message = "endUserId must not be blank")
        @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$", message = "endUserId has an invalid format")
        private String endUserId;

        @NotBlank(message = "firstName must not be blank")
        @Size(max = 50, message = "firstName must not exceed 50 characters")
        private String firstName;

        @NotBlank(message = "lastName must not be blank")
        @Size(max = 50, message = "lastName must not exceed 50 characters")
        private String lastName;
        
        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        @Size(max = 254, message = "email must not exceed 254 characters")
        private String email;

        @NotBlank(message = "phone must not be blank")
        @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "phone has an invalid format")
        private String phone;

        @NotBlank(message = "country must not be blank")
        @Pattern(regexp = "^[A-Z]{2}$", message = "country must be a two-letter uppercase ISO code")
        private String country;

        @NotBlank(message = "locale must not be blank")
        @Pattern(regexp = "^[a-z]{2}(?:-[A-Z]{2})?$", message = "locale has an invalid format")
        private String locale;
    }

    @Data
    public static class Payment {
        @NotNull(message = "totalAmount must not be null")
        @Positive(message = "totalAmount must be greater than zero")
        private Integer totalAmount;

        @NotBlank(message = "currency must not be blank")
        @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a three-letter uppercase ISO code")
        private String currency;

        @NotBlank(message = "paymentType must not be blank")
        @Pattern(regexp = "^SALE$", message = "paymentType must be SALE")
        private String paymentType;

        @NotBlank(message = "paymentMethod must not be blank")
        @Pattern(regexp = "^APM$", message = "paymentMethod must be APM")
        private String paymentMethod;

        @NotBlank(message = "provider must not be blank")
        @Pattern(regexp = "^STRIPE$", message = "provider must be STRIPE")
        private String provider;

        @NotBlank(message = "merchantTxnRef must not be blank")
        @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$", message = "merchantTxnRef has an invalid format")
        private String merchantTxnRef;

        @NotBlank(message = "cancelUrl must not be blank")
        @Pattern(regexp = "^https?://[^\\s]+$", message = "cancelUrl must be a valid HTTP(S) URL")
        private String cancelUrl;

        @NotBlank(message = "successUrl must not be blank")
        @Pattern(regexp = "^https?://[^\\s]+$", message = "successUrl must be a valid HTTP(S) URL")
        private String successUrl;

        @Valid
        @NotNull(message = "lineItems must not be null")
        @NotEmpty(message = "lineItems must not be empty")
        private List<LineItem> lineItems;
    }

    @Data
    public static class LineItem {
        @NotNull(message = "quantity must not be null")
        @Positive(message = "quantity must be greater than zero")
        private Integer quantity;

        @NotBlank(message = "currency must not be blank")
        @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a three-letter uppercase ISO code")
        private String currency;

        @NotBlank(message = "productName must not be blank")
        @Size(max = 100, message = "productName must not exceed 100 characters")
        private String productName;

        @NotNull(message = "unitAmount must not be null")
        @Positive(message = "unitAmount must be greater than zero")
        private Integer unitAmount;
    }
}



