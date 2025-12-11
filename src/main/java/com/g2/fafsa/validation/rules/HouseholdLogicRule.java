package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class HouseholdLogicRule implements EditRule {

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getHousehold() == null) {
            return ValidationResult.fail(getRuleType(), "Household information is required");
        }

        Integer numberInHousehold = application.getHousehold().getNumberInHousehold();
        Integer numberInCollege = application.getHousehold().getNumberInCollege();

        if (numberInHousehold == null) {
            return ValidationResult.fail(getRuleType(), "Number in household is required");
        }

        if (numberInCollege == null) {
            return ValidationResult.fail(getRuleType(), "Number in college is required");
        }

        if (numberInCollege > numberInHousehold) {
            return ValidationResult.fail(getRuleType(),
                    String.format("Number in college (%d) cannot exceed number in household (%d)",
                            numberInCollege, numberInHousehold));
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.HOUSEHOLD_LOGIC;
    }
}
