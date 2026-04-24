package com.sqaproject.service;
import com.sqaproject.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TicketRoutingService {
    private final PiiDetectionService piiDetectionService;
    private final LlmApiClient llmApiClient;

    @Autowired
    public TicketRoutingService(PiiDetectionService piiDetectionService, LlmApiClient llmApiClient) {
        this.piiDetectionService = piiDetectionService;
        this.llmApiClient = llmApiClient;
    }

    public TicketResponse processTicket(SupportTicket ticket) {
        long start = System.currentTimeMillis();
        String sanitized = piiDetectionService.sanitize(ticket.getBody());
        LlmApiClient.LlmResponse llm = llmApiClient.categorize(sanitized);
        long elapsed = System.currentTimeMillis() - start;
        TicketResponse response = new TicketResponse(
            llm.getCategory(), llm.getSuggestedResolution(), llm.getConfidenceScore(), elapsed);
        if (llm.getCategory() == TicketCategory.ESCALATION) {
            System.out.println("ESCALATION triggered for ticket: " + response.getTicketId());
        }
        return response;
    }
}
