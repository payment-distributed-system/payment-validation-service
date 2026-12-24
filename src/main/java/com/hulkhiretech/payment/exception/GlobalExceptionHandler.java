package com.hulkhiretech.payment.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.pojo.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException exception) {
        ErrorResponse errorResponse =
                new ErrorResponse(exception.getErrorCode(), exception.getMessage());
        return ResponseEntity.status(exception.getHttpStatus()).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {
        String fieldMessages = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .distinct()
                .reduce((first, second) -> first + "; " + second)
                .orElse("");
        String objectMessages = exception.getBindingResult().getGlobalErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .distinct()
                .reduce((first, second) -> first + "; " + second)
                .orElse("");
        String message = String.join(
                fieldMessages.isEmpty() || objectMessages.isEmpty() ? "" : "; ",
                fieldMessages,
                objectMessages);
        if (message.isEmpty()) {
            message = ErrorCodeEnum.VALIDATION_ERROR.getErrorMessage();
        }

        ErrorResponse errorResponse =
                new ErrorResponse(ErrorCodeEnum.VALIDATION_ERROR.getErrorCode(), message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception exception) {
        log.error("Unhandled exception", exception);
        ErrorCodeEnum errorCode = ErrorCodeEnum.GENERIC_ERROR;
        ErrorResponse errorResponse =
                new ErrorResponse(errorCode.getErrorCode(), errorCode.getErrorMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
