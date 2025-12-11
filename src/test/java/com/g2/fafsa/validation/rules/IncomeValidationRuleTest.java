package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.Income;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncomeValidationRuleTest {

    private final IncomeValidationRule rule = new IncomeValidationRule();

    @Test
    void shouldPassWithPositiveIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .income(Income.builder()
                        .studentIncome(5000.0)
                        .parentIncome(50000.0)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWithZeroIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .income(Income.builder()
                        .studentIncome(0.0)
                        .parentIncome(0.0)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWithNegativeStudentIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .income(Income.builder()
                        .studentIncome(-1000.0)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Student income cannot be negative"));
    }

    @Test
    void shouldFailWithNegativeParentIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .income(Income.builder()
                        .parentIncome(-5000.0)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Parent income cannot be negative"));
    }

    @Test
    void shouldPassWhenIncomeIsNull() {

        FafsaApplication app = FafsaApplication.builder().build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }
}
