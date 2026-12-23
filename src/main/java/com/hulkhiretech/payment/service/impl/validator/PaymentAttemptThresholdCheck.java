package com.hulkhiretech.payment.service.impl.validator;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.repository.MerchantRequestRepository;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.service.ValidatorCache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RequiredArgsConstructor
@Service
public class PaymentAttemptThresholdCheck implements BusinessValidator {
    private final MerchantRequestRepository merchantRequestRepository;
    private final ValidatorCache validatorCache;

    @Override
    public void validate(PaymentRequest request) {
        log.info("PaymentAttemptThresholdCheck is called");
        Map<String, String> params = validatorCache.getValidatorParams("PAYMENT_ATTEMPT_THRESHOLD_RULE");
        log.info("PaymentAttemptThresholdCheck parameters retrieved from cache: {}", params);
        int threshold = Integer.parseInt(params.get("max_payment_threshold"));
        int durationInMinutes = Integer.parseInt(params.get("duration_in_mins"));
        log.info("PaymentAttemptThresholdCheck parameters - threshold: {}, durationInMinutes: {}", threshold, durationInMinutes);

        Long count = merchantRequestRepository.countByEndUserIdAndCreatedAtAfter(
                request.getUser().getEndUserId(),
                LocalDateTime.now().minusMinutes(durationInMinutes));

        log.info("Found {} payment attempts for endUserId: {}", count, request.getUser().getEndUserId());

        if (count > threshold) {
            throw new ValidationException(
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorCode(),
                    ErrorCodeEnum.PAYMENT_ATTEMPT_THRESHOLD_EXCEEDED.getErrorMessage(),
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }

}
