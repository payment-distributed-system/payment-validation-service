package com.hulkhiretech.payment.service.impl.validator;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.service.BusinessValidator;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service("CHECK1")
public class ValidatorCheck1 implements BusinessValidator {

    @Override
    public void validate(PaymentRequest request) {
        log.info("ValidatorCheck1.validate() called");
        if (request != null
                && request.getUser() != null
                && request.getUser().getFirstName() != null
                && request.getUser().getFirstName().contains("TEMP")) {
            throw new ValidationException(
                    ErrorCodeEnum.FIRST_NAME_TEMP.getErrorCode(),
                    ErrorCodeEnum.FIRST_NAME_TEMP.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }
    }

}
