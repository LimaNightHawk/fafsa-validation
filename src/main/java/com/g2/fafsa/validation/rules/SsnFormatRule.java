package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class SsnFormatRule implements EditRule {

    private static final String SSN_PATTERN = "^\\d{9}$";

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getStudentInfo() == null || application.getStudentInfo().getSsn() == null) {
            return ValidationResult.fail(getRuleType(), "Student SSN is required");
        }

        String ssn = application.getStudentInfo().getSsn();

        if (!ssn.matches(SSN_PATTERN)) {
            return ValidationResult.fail(getRuleType(),
                    "SSN must be exactly 9 digits (no dashes or spaces)");
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.SSN_FORMAT;
    }
}
