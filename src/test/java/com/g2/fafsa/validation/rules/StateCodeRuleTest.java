package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateCodeRuleTest {

    private final StateCodeRule rule = new StateCodeRule();

    @Test
    void shouldPassWithValidStateCode() {

        FafsaApplication app = FafsaApplication.builder()
                .stateOfResidence("CA")
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWithLowercaseStateCode() {

        FafsaApplication app = FafsaApplication.builder()
                .stateOfResidence("ny")
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWithDC() {

        FafsaApplication app = FafsaApplication.builder()
                .stateOfResidence("DC")
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWithTerritory() {

        FafsaApplication app = FafsaApplication.builder()
                .stateOfResidence("PR")
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWithInvalidStateCode() {

        FafsaApplication app = FafsaApplication.builder()
                .stateOfResidence("XX")
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Invalid state code"));
    }

    @Test
    void shouldFailWhenStateIsNull() {

        FafsaApplication app = FafsaApplication.builder().build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }
}
