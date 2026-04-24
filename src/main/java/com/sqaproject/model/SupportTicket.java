package com.sqaproject.model;
public class SupportTicket {
    private String customerId;
    private String subject;
    private String body;
    public SupportTicket() {}
    public SupportTicket(String customerId, String subject, String body) {
        this.customerId = customerId; this.subject = subject; this.body = body;
    }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
