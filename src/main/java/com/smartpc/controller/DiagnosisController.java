package com.smartpc.controller;

import com.smartpc.knowledge.KnowledgeBase;
import com.smartpc.model.DiagnosisRequest;
import com.smartpc.model.DiagnosisResponse;
import com.smartpc.model.DiagnosticRule;
import com.smartpc.service.InferenceEngine;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DiagnosisController {

    private final InferenceEngine inferenceEngine;
    private final KnowledgeBase knowledgeBase;

    public DiagnosisController(InferenceEngine inferenceEngine, KnowledgeBase knowledgeBase) {
        this.inferenceEngine = inferenceEngine;
        this.knowledgeBase = knowledgeBase;
    }

    @PostMapping("/diagnosis")
    public DiagnosisResponse diagnose(@RequestBody DiagnosisRequest request) {
        return inferenceEngine.diagnose(request.symptoms());
    }

    @GetMapping("/rules")
    public List<DiagnosticRule> rules() {
        return knowledgeBase.getRules();
    }
}
