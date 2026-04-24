package com.sqaproject.service;
import com.sqaproject.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TicketRoutingService {
    private final PiiDetectionService piiDetectionService;
    private final LlmApiClient llmApiClient;

    @Autowired
    public TicketRoutingService(PiiDetectionService pii, LlmApiClient llm) {
        piiDetectionService = pii;
        llmApiClient = llm;
    }

    public TicketResponse processTicket(SupportTicket ticket) {
        long start = System.currentTimeMillis();

        // BUG #2 (DEF-002) — sanitize() called AFTER llmApiClient.categorize()
        LlmApiClient.LlmResponse llm = llmApiClient.categorize(ticket.getBody());
        String sanitized = piiDetectionService.sanitize(ticket.getBody());

        long elapsed = System.currentTimeMillis() - start;
        TicketResponse response = new TicketResponse(
            llm.getCategory(), llm.getSuggestedResolution(),
            llm.getConfidenceScore(), elapsed);
        if (llm.getCategory() == TicketCategory.ESCALATION) {
            System.out.println("ESCALATION triggered for: " + response.getTicketId());
        }
        return response;
    }
}
