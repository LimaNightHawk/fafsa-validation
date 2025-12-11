package com.g2.fafsa.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationValidationResponse {

    private boolean valid;
    private List<ValidationResult> results;
    private int totalRules;
    private int passedRules;
    private int failedRules;

    public static ApplicationValidationResponse from(List<ValidationResult> results) {

        long failedCount = results.stream().filter(r -> !r.isPassed()).count();

        return ApplicationValidationResponse.builder()
                .valid(failedCount == 0)
                .results(results)
                .totalRules(results.size())
                .passedRules((int) (results.size() - failedCount))
                .failedRules((int) failedCount)
                .build();
    }
}
