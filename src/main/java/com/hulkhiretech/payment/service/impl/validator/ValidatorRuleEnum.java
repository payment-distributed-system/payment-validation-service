package com.hulkhiretech.payment.service.impl.validator;

import org.springframework.http.HttpStatus;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.service.BusinessValidator;

public enum ValidatorRuleEnum {
    DUPLICATION_TXN_RULE("DUPLICATION_TXN_RULE", DuplicateTxnCheck.class),
    PAYMENT_ATTEMPT_THRESHOLD_RULE("PAYMENT_ATTEMPT_THRESHOLD_RULE", PaymentAttemptThresholdCheck.class);

    private final String validatorName;
    private final Class<? extends BusinessValidator> validatorClass;

    ValidatorRuleEnum(String validatorName, Class<? extends BusinessValidator> validatorClass) {
        this.validatorName = validatorName;
        this.validatorClass = validatorClass;
    }

    public static Class<? extends BusinessValidator> getValidatorClass(String validatorName) {
        for (ValidatorRuleEnum validatorRule : values()) {
            if (validatorRule.validatorName.equals(validatorName)) {
                return validatorRule.validatorClass;
            }
        }

        throw new ValidationException(
                ErrorCodeEnum.UNKNOWN_VALIDATOR.getErrorCode(),
                ErrorCodeEnum.UNKNOWN_VALIDATOR.getErrorMessage() + validatorName,
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
