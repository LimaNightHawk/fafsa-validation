package com.g2.fafsa.controller;

import com.g2.fafsa.model.FafsaApplication;
import com.g2.fafsa.service.ValidationService;
import com.g2.fafsa.validation.ApplicationValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for FAFSA application validation.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    /**
     * Validates a FAFSA application against all configured rules.
     *
     * @param application The FAFSA application data
     * @return ValidationResponse with all rule results
     */
    @PostMapping("/validate")
    public ResponseEntity<ApplicationValidationResponse> validateApplication(
            @RequestBody FafsaApplication application) {

        log.info("Received validation request");
        ApplicationValidationResponse response = validationService.validateApplication(application);
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {

        return ResponseEntity.ok("FAFSA Edit Rule Processor is running");
    }
}
