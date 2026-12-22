package com.smartpc.service;

import com.smartpc.knowledge.KnowledgeBase;
import com.smartpc.model.DiagnosisResponse;
import com.smartpc.model.DiagnosticRule;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Forward chaining: start from the known facts (symptoms) and fire every rule whose
 * conditions they satisfy. Rule conclusions are final diagnoses and are never
 * conditions of other rules, so a single pass over the rules is enough.
 */
@Service
public class InferenceEngine {

    private static final List<String> SEVERITY_ORDER = List.of("HIGH", "MEDIUM", "LOW");

    private final KnowledgeBase knowledgeBase;

    public InferenceEngine(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public DiagnosisResponse diagnose(List<String> symptoms) {
        Set<String> facts = toFacts(symptoms);
        if (facts.isEmpty()) {
            return noDiagnosis("No symptoms provided",
                    "Symptoms are insufficient for diagnosis. Please provide at least one symptom.",
                    List.of(), List.of("See GET /api/rules for the supported symptoms."));
        }

        // Most relevant first: more conditions, then higher severity, then Knowledge Base order.
        List<DiagnosticRule> matches = knowledgeBase.getRules().stream()
                .filter(rule -> facts.containsAll(rule.requiredSymptoms()))
                .sorted(Comparator.comparingInt((DiagnosticRule rule) -> rule.requiredSymptoms().size()).reversed()
                        .thenComparingInt(rule -> SEVERITY_ORDER.indexOf(rule.severity())))
                .toList();

        if (matches.isEmpty()) {
            return insufficientSymptoms(facts);
        }

        List<DiagnosisResponse> others = matches.stream()
                .skip(1)
                .map(rule -> toResponse(rule, List.of()))
                .toList();
        return toResponse(matches.getFirst(), others);
    }

    /** No rule fired: report unknown symptoms and what the closest rules still need. */
    private DiagnosisResponse insufficientSymptoms(Set<String> facts) {
        Set<String> knownSymptoms = knowledgeBase.getRules().stream()
                .flatMap(rule -> rule.requiredSymptoms().stream())
                .collect(Collectors.toSet());

        List<String> recognised = facts.stream().filter(knownSymptoms::contains).sorted().toList();
        List<String> unknown = facts.stream().filter(fact -> !knownSymptoms.contains(fact)).sorted().toList();

        // Partially matched rules, the ones missing the fewest symptoms first.
        List<String> hints = knowledgeBase.getRules().stream()
                .filter(rule -> rule.requiredSymptoms().stream().anyMatch(facts::contains))
                .sorted(Comparator.comparingInt((DiagnosticRule rule) -> missing(rule, facts).size()))
                .limit(3)
                .map(rule -> "For '" + rule.diagnosis() + "', also check for: "
                        + String.join(", ", missing(rule, facts)))
                .toList();

        String explanation = "The symptoms are insufficient for a diagnosis: no rule has all of its conditions met.";
        if (!unknown.isEmpty()) {
            explanation += " Unrecognised symptoms: " + String.join(", ", unknown) + ".";
        }
        return noDiagnosis("No matching diagnosis found", explanation, recognised,
                hints.isEmpty() ? List.of("See GET /api/rules for the supported symptoms.") : hints);
    }

    private List<String> missing(DiagnosticRule rule, Set<String> facts) {
        return rule.requiredSymptoms().stream().filter(symptom -> !facts.contains(symptom)).toList();
    }

    private Set<String> toFacts(List<String> symptoms) {
        if (symptoms == null) {
            return Set.of();
        }
        return symptoms.stream()
                .filter(Objects::nonNull)
                .map(symptom -> symptom.trim().toUpperCase(Locale.ROOT))
                .filter(symptom -> !symptom.isEmpty())
                .collect(Collectors.toSet());
    }

    private DiagnosisResponse toResponse(DiagnosticRule rule, List<DiagnosisResponse> others) {
        String explanation = rule.explanation() + " Rule " + rule.id() + " matched because all of its required"
                + " symptoms were reported: " + String.join(", ", rule.requiredSymptoms()) + ".";
        return new DiagnosisResponse(rule.diagnosis(), rule.severity(), rule.id(), explanation,
                rule.requiredSymptoms(), rule.possibleCauses(), rule.recommendations(), others);
    }

    private DiagnosisResponse noDiagnosis(String diagnosis, String explanation,
                                          List<String> confirmedSymptoms, List<String> recommendations) {
        return new DiagnosisResponse(diagnosis, null, null, explanation,
                confirmedSymptoms, List.of(), recommendations, List.of());
    }
}
