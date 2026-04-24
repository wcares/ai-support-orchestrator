package com.sqaproject.controller;
import com.sqaproject.model.*;
import com.sqaproject.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TicketController {
    @Autowired private TicketRoutingService ticketRoutingService;
    @Autowired private MetricsService metricsService;
    @Autowired private CustomerSatisfactionService satisfactionService;

    @PostMapping("/tickets")
    public ResponseEntity<?> submitTicket(@RequestBody SupportTicket ticket) {
        // BUG #3 (DEF-003) — Wrong error message returned for missing body
        if (ticket.getBody() == null) {
            metricsService.ticketError();
            return ResponseEntity.badRequest().body(Map.of("error", "invalid request"));
        }
        if (ticket.getBody().isEmpty()) {
            metricsService.ticketError();
            return ResponseEntity.badRequest().body(Map.of("error", "body cannot be empty"));
        }
        metricsService.ticketEntered();
        try {
            TicketResponse response = ticketRoutingService.processTicket(ticket);
            metricsService.ticketCompleted(response.getCategory().name(), response.getProcessingTimeMs());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            metricsService.ticketError();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/satisfaction-report")
    public ResponseEntity<?> satisfactionReport() {
        var r = satisfactionService.generateReport();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRespondents", r.totalRespondents());
        result.put("overallMeanScore", String.format("%.2f", r.overallMean()));
        result.put("customerSatisfactionIndex", String.format("%.1f", r.csi()));
        result.put("deploymentThresholdMet", r.meetsThreshold());
        List<Map<String,String>> breakdown = new ArrayList<>();
        for (int i = 0; i < r.questions().length; i++) {
            Map<String,String> q = new LinkedHashMap<>();
            q.put("question", r.questions()[i]);
            q.put("mean", String.format("%.2f", r.means()[i]));
            q.put("stdDev", String.format("%.2f", r.stdDevs()[i]));
            breakdown.add(q);
        }
        result.put("questionBreakdown", breakdown);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/coq-report")
    public ResponseEntity<?> coqReport() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("prevention", Map.of("hours", 18, "cost", 630.00, "percentage", "48.5%"));
        result.put("appraisal", Map.of("hours", 14, "cost", 490.00, "percentage", "37.7%"));
        result.put("internalFailure", Map.of("hours", 5.5, "cost", 192.50, "percentage", "14.8%"));
        result.put("externalFailureActual", Map.of("hours", 0, "cost", 0.00, "percentage", "0.0%"));
        result.put("externalFailureHypothetical", Map.of("hours", 34, "cost", 6190.00));
        result.put("totalActualCoQ", 1312.50);
        result.put("hourlyRate", 35.00);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/defects-report")
    public ResponseEntity<?> defectsReport() {
        List<Map<String, Object>> defects = List.of(
            new LinkedHashMap<>(Map.of(
                "id", "DEF-001",
                "severity", "Major",
                "priority", "High",
                "status", "Closed",
                "linkedTest", "givenVariousPhoneFormats[Format 4]",
                "description", "PHONE_PATTERN regex missing +1 country code support",
                "fix", "Updated regex to include optional +1-prefix"
            )),
            new LinkedHashMap<>(Map.of(
                "id", "DEF-002",
                "severity", "Critical",
                "priority", "Critical",
                "status", "Closed",
                "linkedTest", "givenEscalationTicketWithPii_thenPiiStrippedAndEscalated",
                "description", "PII sanitization executed AFTER LLM call — PII leaked",
                "fix", "Reordered sanitize() to run before llmApiClient.categorize()"
            )),
            new LinkedHashMap<>(Map.of(
                "id", "DEF-003",
                "severity", "Minor",
                "priority", "Medium",
                "status", "Closed",
                "linkedTest", "givenMissingBody_thenReturnsBadRequest",
                "description", "Wrong error message for missing body ('invalid request' instead of 'body is required')",
                "fix", "Updated error message to match contract specification"
            ))
        );
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalDefects", 3);
        result.put("openDefects", 0);
        result.put("closedDefects", 3);
        result.put("defects", defects);
        List<Map<String, String>> risks = List.of(
            Map.of("id", "R-001", "risk", "LLM non-determinism", "mitigation", "Mockito mocks with deterministic responses"),
            Map.of("id", "R-002", "risk", "iFrame/Shadow DOM complexity in Selenium", "mitigation", "Explicit iFrame switching with waits"),
            Map.of("id", "R-003", "risk", "Team schedule conflicts", "mitigation", "Backup role assignments"),
            Map.of("id", "R-004", "risk", "PII regex false negatives", "mitigation", "Comprehensive test data boundary testing")
        );
        result.put("risks", risks);
        return ResponseEntity.ok(result);
    }
}
