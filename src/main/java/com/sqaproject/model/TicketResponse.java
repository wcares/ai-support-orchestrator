package com.sqaproject.model;
import java.util.UUID;
public class TicketResponse {
    private String ticketId;
    private TicketCategory category;
    private String suggestedResolution;
    private double confidenceScore;
    private long processingTimeMs;
    public TicketResponse() {}
    public TicketResponse(TicketCategory category, String suggestedResolution, double confidenceScore, long processingTimeMs) {
        this.ticketId = UUID.randomUUID().toString();
        this.category = category;
        this.suggestedResolution = suggestedResolution;
        this.confidenceScore = confidenceScore;
        this.processingTimeMs = processingTimeMs;
    }
    public String getTicketId() { return ticketId; }
    public TicketCategory getCategory() { return category; }
    public String getSuggestedResolution() { return suggestedResolution; }
    public double getConfidenceScore() { return confidenceScore; }
    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setTicketId(String id) { this.ticketId = id; }
    public void setCategory(TicketCategory c) { this.category = c; }
    public void setSuggestedResolution(String s) { this.suggestedResolution = s; }
    public void setConfidenceScore(double d) { this.confidenceScore = d; }
    public void setProcessingTimeMs(long l) { this.processingTimeMs = l; }
}
