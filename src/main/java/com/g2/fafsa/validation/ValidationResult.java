package com.g2.fafsa.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {

    private EditRuleType ruleType;
    private boolean passed;
    private String message;
    private RuleSeverity severity;

    public static ValidationResult pass(EditRuleType ruleType) {

        return ValidationResult.builder()
                .ruleType(ruleType)
                .passed(true)
                .severity(ruleType.getSeverity())
                .message(ruleType.getDescription() + " passed")
                .build();
    }

    public static ValidationResult fail(EditRuleType ruleType, String message) {

        return ValidationResult.builder()
                .ruleType(ruleType)
                .passed(false)
                .severity(ruleType.getSeverity())
                .message(message)
                .build();
    }
}
