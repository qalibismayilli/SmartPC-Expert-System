package com.smartpc.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * confirmedSymptoms are facts reported by the user; possibleCauses are hypotheses
 * that still need checking. The best match is described by the top-level fields. Any further matching rules
 * are listed in otherMatches, which is left out of the JSON when empty.
 */
public record DiagnosisResponse(
        String diagnosis,
        String severity,
        String matchedRule,
        String explanation,
        List<String> confirmedSymptoms,
        List<String> possibleCauses,
        List<String> recommendations,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) List<DiagnosisResponse> otherMatches) {
}
