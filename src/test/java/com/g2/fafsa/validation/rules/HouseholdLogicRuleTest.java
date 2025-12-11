package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.Household;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HouseholdLogicRuleTest {

    private final HouseholdLogicRule rule = new HouseholdLogicRule();

    @Test
    void shouldPassWhenNumberInCollegeIsLessThanHousehold() {

        FafsaApplication app = FafsaApplication.builder()
                .household(Household.builder()
                        .numberInHousehold(4)
                        .numberInCollege(2)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWhenNumberInCollegeEqualsHousehold() {

        FafsaApplication app = FafsaApplication.builder()
                .household(Household.builder()
                        .numberInHousehold(3)
                        .numberInCollege(3)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWhenNumberInCollegeExceedsHousehold() {

        FafsaApplication app = FafsaApplication.builder()
                .household(Household.builder()
                        .numberInHousehold(2)
                        .numberInCollege(5)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("cannot exceed"));
    }

    @Test
    void shouldFailWhenHouseholdIsNull() {

        FafsaApplication app = FafsaApplication.builder().build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }
}
