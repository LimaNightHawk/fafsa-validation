package com.g2.fafsa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.g2.fafsa.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ValidationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnValidForCompleteValidApplication() throws Exception {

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

        mockMvc.perform(post("/api/v1/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.totalRules").value(7))
                .andExpect(jsonPath("$.passedRules").value(7))
                .andExpect(jsonPath("$.failedRules").value(0));
    }

    @Test
    void shouldReturnInvalidWithMultipleErrors() throws Exception {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .firstName("John")
                        .lastName("Doe")
                        .ssn("invalid")
                        .dateOfBirth("2015-01-01")
                        .build())
                .dependencyStatus("dependent")
                .maritalStatus("married")
                .household(Household.builder()
                        .numberInHousehold(2)
                        .numberInCollege(5)
                        .build())
                .income(Income.builder()
                        .studentIncome(-1000.0)
                        .build())
                .stateOfResidence("XX")
                .build();

        mockMvc.perform(post("/api/v1/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.failedRules").value(7));
    }

    @Test
    void shouldValidateIndependentMarriedStudent() throws Exception {

        FafsaApplication app = FafsaApplication.builder()
                .studentInfo(StudentInfo.builder()
                        .firstName("Alice")
                        .lastName("Johnson")
                        .ssn("111223333")
                        .dateOfBirth("1995-03-20")
                        .build())
                .dependencyStatus("independent")
                .maritalStatus("married")
                .spouseInfo(SpouseInfo.builder()
                        .firstName("Bob")
                        .lastName("Johnson")
                        .ssn("444556666")
                        .build())
                .household(Household.builder()
                        .numberInHousehold(2)
                        .numberInCollege(1)
                        .build())
                .income(Income.builder()
                        .studentIncome(35000.0)
                        .build())
                .stateOfResidence("TX")
                .build();

        mockMvc.perform(post("/api/v1/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.passedRules").value(7));
    }

    @Test
    void healthEndpointShouldReturnOk() throws Exception {

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("FAFSA Edit Rule Processor is running"));
    }
}
