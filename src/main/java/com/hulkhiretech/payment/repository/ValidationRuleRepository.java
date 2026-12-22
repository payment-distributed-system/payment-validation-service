package com.hulkhiretech.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hulkhiretech.payment.entity.ValidationRuleEntity;

public interface ValidationRuleRepository
                extends JpaRepository<ValidationRuleEntity, Long> {

        // create a JPQL for fetching validation_name which is having isActive as true

        @Query("""
                        SELECT v.validatorName
                        FROM ValidationRuleEntity v
                        WHERE v.isActive = :isActive
                        ORDER BY v.priority ASC
                        """)
        List<String> findAllValidatorNamesByActive(
                        @Param("isActive") boolean isActive);

        // Create a Native Sql query for fetching validation_name which is having
        // isActive as true

        @Query(value = """
                        SELECT validator_name
                        FROM validations.validation_rules
                        WHERE is_active = TRUE
                        ORDER BY priority ASC
                        """, nativeQuery = true)
        List<String> findAllActiveValidatorNamesNative();

        @Query("""
                            select distinct vr
                            from ValidationRuleEntity vr
                            left join fetch vr.params
                            where vr.isActive = true
                            order by vr.priority ASC
                        """)
        List<ValidationRuleEntity> findActiveRulesWithParams();

}
