package com.g2.fafsa.validation.rules;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.validation.EditRule;
import com.g2.fafsa.validation.EditRuleType;
import com.g2.fafsa.validation.ValidationResult;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

@Component
public class StudentAgeRule implements EditRule {

    private static final int MINIMUM_AGE = 14;

    @Override
    public ValidationResult validate(FafsaApplication application) {

        if (application.getStudentInfo() == null || application.getStudentInfo().getDateOfBirth() == null) {
            return ValidationResult.fail(getRuleType(), "Student date of birth is required");
        }

        try {
            LocalDate dob = LocalDate.parse(application.getStudentInfo().getDateOfBirth());
            int age = Period.between(dob, LocalDate.now()).getYears();

            if (age < MINIMUM_AGE) {
                return ValidationResult.fail(getRuleType(),
                        String.format("Student must be at least %d years old (current age: %d)", MINIMUM_AGE, age));
            }

            return ValidationResult.pass(getRuleType());
        } catch (Exception e) {
            return ValidationResult.fail(getRuleType(), "Invalid date of birth format. Expected: YYYY-MM-DD");
        }
    }

    @Override
    public EditRuleType getRuleType() {

        return EditRuleType.STUDENT_AGE;
    }
}
