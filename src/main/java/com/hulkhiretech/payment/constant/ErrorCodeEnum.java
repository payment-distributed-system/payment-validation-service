package com.hulkhiretech.payment.constant;

public enum ErrorCodeEnum {
    
    GENERIC_ERROR("10000", "Something went wrong"),
    FIRST_NAME_TEMP("10001", "First name must not contain TEMP"),
    EMPTY_JSON_REQUEST_BODY("10002", "JSON request body must not be null or empty"),
    EMPTY_REQUEST_SIGNATURE("10003", "Request signature must not be null or empty"),
    UNKNOWN_VALIDATOR("10004", "Unknown validator name: "),
    CANONICAL_JSON_SERIALIZATION_FAILED("10005", "Unable to serialize value as canonical JSON"),
    JSON_PREPARATION_FAILED("10006", "Unable to prepare JSON"),
    JSON_OBJECT_PREPARATION_FAILED("10007", "Unable to prepare JSON object"),
    HMAC_GENERATION_FAILED("10008", "Unable to generate HMAC-SHA256 signature"),
    READ_LISTENER_MISSING("10009", "ReadListener must not be null"),
    DUPLICATE_MERCHANT_TXN_REFERENCE("10010", "Transaction is failed due to duplicate merchant transaction reference"),
    PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED("10011", "Payment attempt threshold exceeded"),
    HTTP_SERVICE_FAILED("10012", "HTTP service call failed"),
    INVALID_CHECKOUT_SESSION_RESPONSE("10013", "Invalid checkout session response received"),
    STRIPE_ERROR("10014", "Stripe checkout session request failed"),
    VALIDATION_ERROR("10015", "Request validation failed"),
    UNABLE_TO_CONNECT_TO_STRIPE_PROVIDER("10016", "Unable to connect to Stripe provider");

    private final String errorCode;
    private final String errorMessage;

    private  ErrorCodeEnum(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
