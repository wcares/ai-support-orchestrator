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
        if (ticket.getBody() == null) {
            metricsService.ticketError();
            return ResponseEntity.badRequest().body(Map.of("error", "body is required"));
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
}
