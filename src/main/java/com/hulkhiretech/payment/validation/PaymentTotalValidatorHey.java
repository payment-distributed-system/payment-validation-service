package com.hulkhiretech.payment.validation;

import com.hulkhiretech.payment.pojo.PaymentRequest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PaymentTotalValidatorHey
        implements ConstraintValidator<ValidPaymentTotal, PaymentRequest.Payment> {

    @Override
    public boolean isValid(PaymentRequest.Payment payment,
            ConstraintValidatorContext context) {
        if (payment == null
                || payment.getTotalAmount() == null
                || payment.getLineItems() == null) {
            return true;
        }

        long lineItemsTotal = 0L;

        try {
            for (PaymentRequest.LineItem lineItem : payment.getLineItems()) {
                if (lineItem == null
                        || lineItem.getQuantity() == null
                        || lineItem.getUnitAmount() == null) {
                    return true;
                }

                lineItemsTotal = Math.addExact(
                        lineItemsTotal,
                        (long) lineItem.getQuantity() * (long) lineItem.getUnitAmount());
            }
        } catch (ArithmeticException exception) {
            return false;
        }

        return lineItemsTotal == payment.getTotalAmount().longValue();
    }
}
