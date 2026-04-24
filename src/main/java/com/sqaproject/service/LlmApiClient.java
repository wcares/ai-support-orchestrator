package com.sqaproject.service;
import com.sqaproject.model.TicketCategory;
public interface LlmApiClient {
    LlmResponse categorize(String sanitizedBody);
    class LlmResponse {
        private TicketCategory category;
        private String suggestedResolution;
        private double confidenceScore;
        public LlmResponse(TicketCategory category, String suggestedResolution, double confidenceScore) {
            this.category = category;
            this.suggestedResolution = suggestedResolution;
            this.confidenceScore = confidenceScore;
        }
        public TicketCategory getCategory() { return category; }
        public String getSuggestedResolution() { return suggestedResolution; }
        public double getConfidenceScore() { return confidenceScore; }
    }
}
