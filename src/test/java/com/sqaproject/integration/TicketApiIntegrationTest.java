package com.sqaproject.integration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqaproject.model.*;
import com.sqaproject.service.LlmApiClient;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TicketApiIntegrationTest {
    @Autowired MockMvc mockMvc;
    @MockBean LlmApiClient llmApiClient;
    @Autowired ObjectMapper objectMapper;

    @AfterEach void cleanup() { Mockito.reset(llmApiClient); }

    @Test void givenValidBillingTicket_thenReturnsStructuredResponse() throws Exception {
        when(llmApiClient.categorize(anyString())).thenReturn(
            new LlmApiClient.LlmResponse(TicketCategory.BILLING, "Check billing history in account settings.", 0.92));
        mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SupportTicket("C-001","Invoice","Charged twice"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.ticketId").isNotEmpty())
            .andExpect(jsonPath("$.category").value("BILLING"))
            .andExpect(jsonPath("$.confidenceScore").value(0.92));
    }

    @Test void givenMissingBody_thenReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SupportTicket("C-002","Reset",null))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("body is required"));
    }

    @Test void givenEmptyBody_thenReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SupportTicket("C-003","Help",""))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("body cannot be empty"));
    }

    @Test void givenEscalationTicketWithPii_thenPiiStrippedAndEscalated() throws Exception {
        when(llmApiClient.categorize(anyString())).thenAnswer(inv -> {
            String body = inv.getArgument(0);
            assert !body.contains("@") : "PII leaked!";
            return new LlmApiClient.LlmResponse(TicketCategory.ESCALATION, "Escalating immediately.", 0.98);
        });
        mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new SupportTicket("C-004","Urgent",
                "Contact my lawyer. Email: angry@test.com"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.category").value("ESCALATION"));
    }

    @Test void givenHealthEndpoint_thenReturnsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }
}
