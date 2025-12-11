package com.g2.fafsa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FafsaApplication {

    private StudentInfo studentInfo;
    private String dependencyStatus;
    private String maritalStatus;
    private SpouseInfo spouseInfo;
    private Household household;
    private Income income;
    private String stateOfResidence;
}
