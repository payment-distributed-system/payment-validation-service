package com.hulkhiretech.payment.service.impl.validator;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.repository.MerchantRequestRepository;
import com.hulkhiretech.payment.service.BusinessValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentAttemptThresholdCheck implements BusinessValidator {
    private final MerchantRequestRepository merchantRequestRepository;

    @Override
    public void validate(PaymentRequest request) {
        log.info("PaymentAttemptThresholdCheck is called");
        int DurationInMinutes = 5;
        int Threshold = 5;
        Long count= merchantRequestRepository.countByEndUserIdAndCreatedAtAfter(request.getUser().getEndUserId(), 
        LocalDateTime.now().minusMinutes(DurationInMinutes));

        if (count > Threshold) {
            throw new ValidationException(
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorCode(),
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorMessage(),
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }

}
