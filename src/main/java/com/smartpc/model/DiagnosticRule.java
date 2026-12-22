package com.smartpc.model;

import java.util.List;

/** An IF-THEN rule: IF all required symptoms are present THEN the diagnosis holds. */
public record DiagnosticRule(
        String id,
        List<String> requiredSymptoms,
        String diagnosis,
        String severity,
        String explanation,
        List<String> possibleCauses,
        List<String> recommendations) {
}
