package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.StudentInfo;
import com.g2.fafsa.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentAgeRuleTest {

    private final StudentAgeRule rule = new StudentAgeRule();

    @Test
    void shouldPassWhenStudentIs14YearsOld() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .dateOfBirth(LocalDate.now().minusYears(14).toString())
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldPassWhenStudentIsOver14() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .dateOfBirth(LocalDate.now().minusYears(20).toString())
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldFailWhenStudentIsUnder14() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .dateOfBirth(LocalDate.now().minusYears(10).toString())
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("at least 14 years old"));
    }

    @Test
    void shouldFailWhenDateOfBirthIsNull() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder().build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
    }

    @Test
    void shouldFailWhenDateOfBirthIsInvalidFormat() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .dateOfBirth("invalid-date")
                        .build())
                .build();

        ValidationResult result = rule.validate(app);
        assertFalse(result.isPassed());
        assertTrue(result.getMessage().contains("Invalid date"));
    }
}
