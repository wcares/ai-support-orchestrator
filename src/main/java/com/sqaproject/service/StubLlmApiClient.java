package com.sqaproject.service;
import com.sqaproject.model.TicketCategory;
import org.springframework.stereotype.Component;

@Component
public class StubLlmApiClient implements LlmApiClient {
    @Override
    public LlmResponse categorize(String sanitizedBody) {
        String lower = sanitizedBody.toLowerCase();
        if (lower.contains("lawyer") || lower.contains("unacceptable") || lower.contains("sue")) {
            return new LlmResponse(TicketCategory.ESCALATION, "Escalating to on-call agent immediately.", 0.98);
        } else if (lower.contains("bill") || lower.contains("charge") || lower.contains("invoice") || lower.contains("payment")) {
            return new LlmResponse(TicketCategory.BILLING, "Check billing history in account settings.", 0.92);
        } else if (lower.contains("crash") || lower.contains("error") || lower.contains("bug") || lower.contains("not working")) {
            return new LlmResponse(TicketCategory.TECHNICAL_SUPPORT, "Try clearing cache and restarting the application.", 0.88);
        } else if (lower.contains("account") || lower.contains("password") || lower.contains("login") || lower.contains("access")) {
            return new LlmResponse(TicketCategory.ACCOUNT_MANAGEMENT, "Reset your password via the account settings page.", 0.90);
        } else {
            return new LlmResponse(TicketCategory.GENERAL_INQUIRY, "A support agent will follow up shortly.", 0.75);
        }
    }
}
