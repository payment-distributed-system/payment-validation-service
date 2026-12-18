package com.hulkhiretech.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hulkhiretech.payment.entity.MerchantPaymentRequestEntity;

public interface MerchantRequestRepository
        extends JpaRepository<MerchantPaymentRequestEntity, Long> {

    Optional<MerchantPaymentRequestEntity> findByMerchantTxnReference(String merchantTxnReference);
}
