package com.hulkhiretech.payment.service.cache;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payment.entity.ValidationRuleEntity;
import com.hulkhiretech.payment.repository.ValidationRuleRepository;
import com.hulkhiretech.payment.service.ValidatorCache;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service

@ConditionalOnProperty(name = "validator.type", havingValue = "redis", matchIfMissing = true)
public class ValidatorCacheRedis implements ValidatorCache {

    private final RedisTemplate<String, String> redisTemplate;
    private final ListOperations<String, String> listOperations;
    private final HashOperations<String, String, String> hashOperations;

    private final ValidationRuleRepository validationRuleRepository;

    public ValidatorCacheRedis(RedisTemplate<String, String> redisTemplate,
                               ValidationRuleRepository validationRuleRepository) {
        this.redisTemplate = redisTemplate;
        this.listOperations = redisTemplate.opsForList();
        this.hashOperations = redisTemplate.opsForHash();
        this.validationRuleRepository = validationRuleRepository;
    }

    public List<String> getValidatorRules() {
        return listOperations.range("validatorRules", 0, -1);

    }
    public void setValidatorRules(List<String> validatorRules) {
        redisTemplate.delete("validatorRules");
        if (validatorRules != null && !validatorRules.isEmpty()) {
            listOperations.rightPushAll("validatorRules", validatorRules);
        }  
    }    

    
    public Map<String, String> getValidatorParams(String validatorName) {
        return hashOperations.entries("validator-params-" + validatorName);
    }

    private void setValidationParams(String validatorName, Map<String,String> paramMap) {
      redisTemplate.delete("validator-params-" + validatorName);
      if (paramMap != null && !paramMap.isEmpty()) {
          hashOperations.putAll("validator-params-" + validatorName, paramMap);
      }
    }

    @PostConstruct
    public void  init() {
        log.info("Initializing ValidatorCacheRedis");
        List<String> validatorRules = getValidatorRules();
        log.info("Retrieved validator rules: {}", validatorRules);
        if(validatorRules != null && !validatorRules.isEmpty()) {
            log.info("Validator rules already loaded {}", validatorRules);
            return;
        }
        List<ValidationRuleEntity> validationRules=validationRuleRepository.findActiveRulesWithParams();

        validatorRules = validationRules.stream()
                .map(ValidationRuleEntity::getValidatorName)
                .collect(Collectors.toList());
        
        setValidatorRules(validatorRules);

        validationRules.forEach(rule -> {
            Map<String, String> paramMap = rule.getParams().stream()
                    .collect(Collectors.toMap(
                            param -> param.getParamName(),
                            param -> param.getParamValue()
                    ));
                
                log.info("Setting validator parameters for {}: {}", rule.getValidatorName(), paramMap);
                setValidationParams(rule.getValidatorName(), paramMap);
                log.info("Validator parameters for {} loaded into Redis", rule.getValidatorName());
        });

        log.info("Validator rules loaded into Redis: {}", validatorRules);
    }
    

    
}
