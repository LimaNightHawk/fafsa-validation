package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.Income;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DependentParentIncomeRuleTest {

    private final DependentParentIncomeRule rule = new DependentParentIncomeRule();

    @Test
    void shouldPassWhenDependentHasParentIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .dependencyStatus("dependent")
                .income(Income.builder()
                        .parentIncome(50000.0)
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWhenIndependentAndNoParentIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .dependencyStatus("independent")
                .income(Income.builder().build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWhenDependentWithoutParentIncome() {

        FafsaApplication app = FafsaApplication.builder()
                .dependencyStatus("dependent")
                .income(Income.builder().build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Parent income is required"));
    }

    @Test
    void shouldFailWhenDependentWithNoIncomeSection() {

        FafsaApplication app = FafsaApplication.builder()
                .dependencyStatus("dependent")
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }
}
