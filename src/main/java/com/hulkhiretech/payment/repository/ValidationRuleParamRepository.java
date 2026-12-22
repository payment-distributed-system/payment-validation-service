package com.hulkhiretech.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hulkhiretech.payment.entity.ValidationRuleParamEntity;

public interface ValidationRuleParamRepository
        extends JpaRepository<ValidationRuleParamEntity, Long> {
}
