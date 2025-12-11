package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class IncomeValidationRule implements EditRule {

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getIncome() == null) {
            return ValidationResult.pass(getRuleType()); // Income section is optional
        }

        Double studentIncome = application.getIncome().getStudentIncome();
        Double parentIncome = application.getIncome().getParentIncome();

        if (studentIncome != null && studentIncome < 0) {
            return ValidationResult.fail(getRuleType(),
                    "Student income cannot be negative");
        }

        if (parentIncome != null && parentIncome < 0) {
            return ValidationResult.fail(getRuleType(),
                    "Parent income cannot be negative");
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.INCOME_VALIDATION;
    }
}
