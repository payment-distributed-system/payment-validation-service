package com.hulkhiretech.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hulkhiretech.payment.entity.ValidationRuleEntity;

public interface ValidationRuleRepository
        extends JpaRepository<ValidationRuleEntity, Long> {
}
