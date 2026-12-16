package com.hulkhiretech.payment.service.impl.validator;

import com.hulkhiretech.payment.service.BusinessValidator;

public enum ValidatorRuleEnum {
    CHECK1("CHECK1", ValidatorCheck1.class),
    CHECK2("CHECK2", ValidatorCheck2.class);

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

        throw new IllegalArgumentException("Unknown validator name: " + validatorName);
    }
}
