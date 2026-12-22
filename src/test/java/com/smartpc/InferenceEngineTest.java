package com.smartpc;

import com.smartpc.knowledge.KnowledgeBase;
import com.smartpc.model.DiagnosisResponse;
import com.smartpc.service.InferenceEngine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InferenceEngineTest {

    private final InferenceEngine engine = new InferenceEngine(new KnowledgeBase());

    @Test
    void diagnosesPowerSupplyIssue() {
        DiagnosisResponse response = engine.diagnose(
                List.of("COMPUTER_NOT_TURNING_ON", "POWER_INDICATOR_OFF", "NO_FAN_NOISE"));

        assertEquals("R001", response.matchedRule());
        assertEquals("HIGH", response.severity());
        assertTrue(response.otherMatches().isEmpty());
    }

    @Test
    void returnsMessageWhenNoRuleMatches() {
        // Only part of R001's conditions, so the rule must not fire.
        DiagnosisResponse response = engine.diagnose(List.of("COMPUTER_NOT_TURNING_ON"));

        assertEquals("No matching diagnosis found", response.diagnosis());
        assertNull(response.matchedRule());
    }

    @Test
    void handlesEmptyInput() {
        assertEquals("No symptoms provided", engine.diagnose(List.of()).diagnosis());
        assertEquals("No symptoms provided", engine.diagnose(null).diagnosis());
    }

    @Test
    void ordersMultipleMatchesByNumberOfRequiredSymptoms() {
        DiagnosisResponse response = engine.diagnose(List.of(
                "SLOW_PERFORMANCE", "PROGRAMS_OPEN_SLOWLY", "DISK_CLICKING_NOISE", "FILE_ERRORS"));

        assertEquals("R007", response.matchedRule()); // 3 required symptoms
        assertEquals(1, response.otherMatches().size());
        assertEquals("R004", response.otherMatches().getFirst().matchedRule()); // 2 required symptoms
    }

    @Test
    void diagnosesEachNewRule() {
        assertRule("R009", "BLACK_SCREEN", "BEEP_CODES_AT_STARTUP");
        assertRule("R010", "HIGH_CPU_USAGE", "SYSTEM_FREEZES");
        assertRule("R011", "DEVICE_NOT_WORKING", "RECENT_DRIVER_UPDATE");
        assertRule("R012", "WINDOWS_NOT_BOOTING", "BOOT_ERROR_MESSAGE");
        assertRule("R013", "BLUE_SCREEN", "UNEXPECTED_RESTART");
        assertRule("R014", "USB_DEVICE_NOT_DETECTED", "DEVICE_NOT_WORKING");
        assertRule("R015", "NO_SOUND", "SPEAKERS_CONNECTED");
    }

    @Test
    void returnsAllMatchingDiagnoses() {
        DiagnosisResponse response = engine.diagnose(List.of(
                "DEVICE_NOT_WORKING", "RECENT_DRIVER_UPDATE", "USB_DEVICE_NOT_DETECTED"));

        assertEquals("R011", response.matchedRule());
        assertEquals("R014", response.otherMatches().getFirst().matchedRule());
    }

    @Test
    void putsHigherSeverityFirstWhenMatchesAreEquallySpecific() {
        // R004 (MEDIUM) comes before R009 (HIGH) in the Knowledge Base.
        DiagnosisResponse response = engine.diagnose(List.of(
                "SLOW_PERFORMANCE", "PROGRAMS_OPEN_SLOWLY", "BLACK_SCREEN", "BEEP_CODES_AT_STARTUP"));

        assertEquals("R009", response.matchedRule());
        assertEquals("R004", response.otherMatches().getFirst().matchedRule());
    }

    @Test
    void explainsInsufficientSymptoms() {
        DiagnosisResponse response = engine.diagnose(List.of("blue_screen", "STRANGE_SMELL"));

        assertEquals(List.of("BLUE_SCREEN"), response.confirmedSymptoms());
        assertTrue(response.explanation().contains("STRANGE_SMELL"));
        assertTrue(response.recommendations().getFirst().contains("UNEXPECTED_RESTART"));
    }

    private void assertRule(String ruleId, String... symptoms) {
        DiagnosisResponse response = engine.diagnose(List.of(symptoms));

        assertEquals(ruleId, response.matchedRule());
        assertEquals(List.of(symptoms), response.confirmedSymptoms());
        assertFalse(response.possibleCauses().isEmpty());
    }
}
