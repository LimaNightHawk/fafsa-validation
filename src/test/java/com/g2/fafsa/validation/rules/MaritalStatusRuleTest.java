package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.SpouseInfo;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaritalStatusRuleTest {

    private final MaritalStatusRule rule = new MaritalStatusRule();

    @Test
    void shouldPassWhenSingleWithNoSpouseInfo() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("single")
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWhenMarriedWithCompleteSpouseInfo() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("married")
                .spouseInfo(SpouseInfo.builder()
                        .firstName("John")
                        .lastName("Doe")
                        .ssn("987654321")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWhenMarriedWithoutSpouseInfo() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("married")
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Spouse information is required"));
    }

    @Test
    void shouldFailWhenMarriedWithMissingSpouseFirstName() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("married")
                .spouseInfo(SpouseInfo.builder()
                        .lastName("Doe")
                        .ssn("987654321")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("first name"));
    }

    @Test
    void shouldFailWhenMarriedWithMissingSpouseLastName() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("married")
                .spouseInfo(SpouseInfo.builder()
                        .firstName("John")
                        .ssn("987654321")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("last name"));
    }

    @Test
    void shouldFailWhenMarriedWithMissingSpouseSSN() {

        FafsaApplication app = FafsaApplication.builder()
                .maritalStatus("married")
                .spouseInfo(SpouseInfo.builder()
                        .firstName("John")
                        .lastName("Doe")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("SSN"));
    }
}
