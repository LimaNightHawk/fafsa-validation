package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class MaritalStatusRule implements EditRule {

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getMaritalStatus() == null) {
            return ValidationResult.fail(getRuleType(), "Marital status is required");
        }

        // Only validate if student is married
        if (!"married".equalsIgnoreCase(application.getMaritalStatus())) {
            return ValidationResult.pass(getRuleType());
        }

        // For married students, spouse information is required
        if (application.getSpouseInfo() == null) {
            return ValidationResult.fail(getRuleType(),
                    "Spouse information is required for married students");
        }

        if (application.getSpouseInfo().getFirstName() == null ||
                application.getSpouseInfo().getFirstName().trim().isEmpty()) {
            return ValidationResult.fail(getRuleType(),
                    "Spouse first name is required for married students");
        }

        if (application.getSpouseInfo().getLastName() == null ||
                application.getSpouseInfo().getLastName().trim().isEmpty()) {
            return ValidationResult.fail(getRuleType(),
                    "Spouse last name is required for married students");
        }

        if (application.getSpouseInfo().getSsn() == null ||
                application.getSpouseInfo().getSsn().trim().isEmpty()) {
            return ValidationResult.fail(getRuleType(),
                    "Spouse SSN is required for married students");
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.MARITAL_STATUS;
    }
}
