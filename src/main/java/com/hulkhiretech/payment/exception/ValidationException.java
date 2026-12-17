package com.hulkhiretech.payment.exception;

import org.springframework.http.HttpStatus;

public class ValidationException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus httpStatus;

    public ValidationException(String errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public ValidationException(
            String errorCode,
            String message,
            HttpStatus httpStatus,
            Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return getMessage();
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
