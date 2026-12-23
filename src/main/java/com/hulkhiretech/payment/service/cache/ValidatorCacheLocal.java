package com.hulkhiretech.payment.service.cache;

import jakarta.annotation.PostConstruct;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.entity.ValidationRuleEntity;
import com.hulkhiretech.payment.repository.ValidationRuleRepository;
import com.hulkhiretech.payment.service.ValidatorCache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
@ConditionalOnProperty(name = "validator.type", havingValue = "local")
public class ValidatorCacheLocal implements ValidatorCache {
    private final ValidationRuleRepository validationRuleRepository;

    List<String> validatorRules;
    Map<String, Map<String, String>> validatorParams;

    @PostConstruct
    public void init() {
        log.info("Initializing ValidatorCache");
        List<ValidationRuleEntity> validationRules = validationRuleRepository.findActiveRulesWithParams();

        validatorRules = validationRules.stream()
                .map(ValidationRuleEntity::getValidatorName)
                .toList();

        validatorParams = new HashMap<>();
        validationRules.forEach(rule -> {
            Map<String, String> paramMap = rule.getParams().stream()
                    .collect(Collectors.toMap(
                            param -> param.getParamName(),
                            param -> param.getParamValue()
                    ));
            validatorParams.put(rule.getValidatorName(), paramMap);
        });


        log.info("Validator rules loaded: {}", validatorRules);
        log.info("Validator parameters loaded: {}", validatorParams);
        log.info("Validator data loaded");
    }

    @Override
    public List<String> getValidatorRules() {
        return validatorRules;
    }

    @Override
    public Map<String, String> getValidatorParams(String validatorName) {
        return validatorParams.get(validatorName);
    }


}