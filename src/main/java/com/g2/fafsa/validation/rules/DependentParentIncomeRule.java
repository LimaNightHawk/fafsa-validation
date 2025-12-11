package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class DependentParentIncomeRule implements EditRule {

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getDependencyStatus() == null) {
            return ValidationResult.fail(getRuleType(), "Dependency status is required");
        }

        // Only validate if student is dependent
        if (!"dependent".equalsIgnoreCase(application.getDependencyStatus())) {
            return ValidationResult.pass(getRuleType());
        }

        // For dependent students, parent income is required
        if (application.getIncome() == null || application.getIncome().getParentIncome() == null) {
            return ValidationResult.fail(getRuleType(),
                    "Parent income is required for dependent students");
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.DEPENDENT_PARENT_INCOME;
    }
}
