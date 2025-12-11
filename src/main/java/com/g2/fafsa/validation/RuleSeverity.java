package com.g2.fafsa.validation;

public enum RuleSeverity {
    ERROR,    // Blocks application - must be fixed
    WARNING   // Suspicious but doesn't block - should be reviewed
}
