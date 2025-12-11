package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.StudentInfo;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SsnFormatRuleTest {

    private final SsnFormatRule rule = new SsnFormatRule();

    @Test
    void shouldPassWithValid9DigitSSN() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .ssn("123456789")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWithSsnContainingDashes() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .ssn("123-45-6789")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }

    @Test
    void shouldFailWithSsnTooShort() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .ssn("12345")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }

    @Test
    void shouldFailWithSsnContainingLetters() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .ssn("12345678A")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }

    @Test
    void shouldFailWhenSsnIsNull() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder().build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }
}
