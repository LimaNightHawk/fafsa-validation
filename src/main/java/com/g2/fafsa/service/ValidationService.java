package com.g2.fafsa.service;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.ApplicationValidationResponse;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.ValidationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service that orchestrates the execution of all validation rules.
 * Uses Strategy Pattern to apply all registered rules to applications.
 */
@Slf4j
@Service
public class ValidationService {

    private final List<EditRule> rules;

    public ValidationService(List<EditRule> rules) {

        this.rules = rules;
        log.info("ValidationService initialized with {} rules", rules.size());
    }

    /**
     * Validates a FAFSA application by applying all registered rules.
     * Collects all validation results (does not fail-fast).
     *
     * @param application The FAFSA application to validate
     * @return ApplicationValidationResponse containing all validation results
     */
    public ApplicationValidationResponse validateApplication(FafsaApplication application) {

        log.debug("Starting validation for application");

        // Apply all rules and collect results
        List<ValidationResult> results = rules.stream()
                .map(rule -> {
                    try {
                        ValidationResult result = rule.validate(application);
                        log.debug("Rule {} result: {}", rule.getRuleType(), result.isPassed() ? "PASS" : "FAIL");
                        return result;
                    } catch (Exception e) {
                        log.error("Error executing rule {}: {}", rule.getRuleType(), e.getMessage(), e);
                        return ValidationResult.fail(rule.getRuleType(),
                                "Internal error during validation: " + e.getMessage());
                    }
                })
                .collect(Collectors.toList());

        ApplicationValidationResponse response = ApplicationValidationResponse.from(results);
        log.info("Validation completed: {} passed, {} failed",
                response.getPassedRules(), response.getFailedRules());

        return response;
    }
}
