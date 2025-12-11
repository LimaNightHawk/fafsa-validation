package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class StateCodeRule implements EditRule {

    private static final Set<String> VALID_STATE_CODES = Set.of(
            "AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA",
            "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD",
            "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH", "NJ",
            "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC",
            "SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY",
            "DC", "PR", "VI", "GU", "AS", "MP"
    );

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getStateOfResidence() == null) {
            return ValidationResult.fail(getRuleType(), "State of residence is required");
        }

        String state = application.getStateOfResidence().toUpperCase();

        if (!VALID_STATE_CODES.contains(state)) {
            return ValidationResult.fail(getRuleType(),
                    String.format("Invalid state code: '%s'. Must be a valid US state or territory abbreviation",
                            application.getStateOfResidence()));
        }

        return ValidationResult.pass(getRuleType());
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.STATE_CODE;
    }
}
