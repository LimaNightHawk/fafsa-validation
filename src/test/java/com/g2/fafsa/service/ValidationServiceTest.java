package com.g2.fafsa.service;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.model.Household;
import com.g2.fafsa.model.Income;
import com.g2.fafsa.model.StudentInfo;
import com.g2.fafsa.validation.ApplicationValidationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ValidationServiceTest {

    @Autowired
    private ValidationService validationService;

    @Test
    void shouldValidateAllRules() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .firstName("Jane")
                        .lastName("Smith")
                        .ssn("123456789")
                        .dateOfBirth("2003-05-15")
                        .build())
                .dependencyStatus("dependent")
                .maritalStatus("single")
                .household(Household.builder()
                        .numberInHousehold(4)
                        .numberInCollege(1)
                        .build())
                .income(Income.builder()
                        .studentIncome(5000.0)
                        .parentIncome(65000.0)
                        .build())
                .stateOfResidence("CA")
                .build();

        ApplicationValidationResponse response = validationService.validateApplication(app);

        assertNotNull(response);
        assertTrue(response.isValid());
        assertEquals(7, response.getTotalRules());
        assertEquals(7, response.getPassedRules());
        assertEquals(0, response.getFailedRules());
    }

    @Test
    void shouldCollectAllErrors() {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .ssn("bad")
                        .dateOfBirth("2020-01-01")
                        .build())
                .dependencyStatus("dependent")
                .maritalStatus("married")
                .household(Household.builder()
                        .numberInHousehold(1)
                        .numberInCollege(10)
                        .build())
                .income(Income.builder()
                        .studentIncome(-500.0)
                        .build())
                .stateOfResidence("ZZ")
                .build();

        ApplicationValidationResponse response = validationService.validateApplication(app);

        assertNotNull(response);
        assertFalse(response.isValid());
        assertTrue(response.getFailedRules() > 0);
        assertEquals(7, response.getTotalRules());
    }
}
