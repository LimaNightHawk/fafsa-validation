package com.g2.fafsa.validation;

import com.g2.fafsa.model.FafsaApplication;

/**
 * Strategy Pattern interface for FAFSA validation rules.
 * Each rule implementation validates a specific aspect of the application.
 */
public interface EditRule {

    /**
     * Validates the FAFSA application according to this rule's logic.
     *
     * @param application The FAFSA application to validate
     * @return ValidationResult indicating pass/fail with appropriate message
     */
    ValidationResult validate(FafsaApplication application);

    /**
     * Returns the rule type this implementation validates.
     *
     * @return The EditRuleType enum value
     */
    EditRuleType getRuleType();
}
