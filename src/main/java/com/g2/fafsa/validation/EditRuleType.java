package com.g2.fafsa.validation;

import lombok.Getter;

@Getter
public enum EditRuleType {
    STUDENT_AGE("E001", "Student Age Validation", RuleSeverity.ERROR),
    SSN_FORMAT("E002", "SSN Format Validation", RuleSeverity.ERROR),
    DEPENDENT_PARENT_INCOME("E003", "Dependent Parent Income Required", RuleSeverity.ERROR),
    INCOME_VALIDATION("E004", "Income Non-Negative Validation", RuleSeverity.ERROR),
    HOUSEHOLD_LOGIC("E005", "Household Logic Validation", RuleSeverity.ERROR),
    STATE_CODE("E006", "Valid State Code", RuleSeverity.ERROR),
    MARITAL_STATUS("E007", "Marital Status Validation", RuleSeverity.ERROR);

    private final String code;
    private final String description;
    private final RuleSeverity severity;

    EditRuleType(String code, String description, RuleSeverity severity) {

        this.code = code;
        this.description = description;
        this.severity = severity;
    }
}
