package com.hulkhiretech.payment.service.impl.validator;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.constant.ErrorCodeEnum;
import com.hulkhiretech.payment.entity.MerchantPaymentRequestEntity;
import com.hulkhiretech.payment.exception.ValidationException;
import com.hulkhiretech.payment.pojo.PaymentRequest;
import com.hulkhiretech.payment.repository.MerchantRequestRepository;
import com.hulkhiretech.payment.service.BusinessValidator;
import com.hulkhiretech.payment.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class DuplicateTxnCheck implements BusinessValidator {
    private final MerchantRequestRepository merchantRequestRepository;
    private final JsonUtil jsonUtil;

    @Override
    public void validate(PaymentRequest request) {
        log.info("===>DuplicateTxnCheck called");

        String transactionRequest=jsonUtil.convertObjectToJson(request);

        MerchantPaymentRequestEntity merchantRequestEntity = new MerchantPaymentRequestEntity();
            merchantRequestEntity.setEndUserId(request.getUser().getEndUserId());
            merchantRequestEntity.setMerchantTxnReference(request.getPayment().getMerchantTxnRef());
            merchantRequestEntity.setTransactionRequest(transactionRequest);

        try {
            merchantRequestRepository.save(merchantRequestEntity);
            log.info("successfully saved in the database");
        } catch (DataIntegrityViolationException e) {
            log.error("DuplicateTxnCheck.validate() - Duplicate transaction reference found: {}", request.getPayment().getMerchantTxnRef(), e);
            throw new ValidationException(
                    ErrorCodeEnum.DUPLICATE_MERCHANT_TXN_REFERENCE.getErrorCode(),
                    ErrorCodeEnum.DUPLICATE_MERCHANT_TXN_REFERENCE.getErrorMessage(),
                    HttpStatus.BAD_REQUEST);
        }
        
    }

}