package com.sqaproject.service;
import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MetricsService {
    private final Counter billingCounter;
    private final Counter technicalCounter;
    private final Counter accountCounter;
    private final Counter generalCounter;
    private final Counter escalationCounter;
    private final Counter errorCounter;
    private final Timer processingTimer;
    private final AtomicInteger ticketsInQueue = new AtomicInteger(0);

    public MetricsService(MeterRegistry registry) {
        billingCounter    = Counter.builder("tickets_processed_total").tag("category","billing").register(registry);
        technicalCounter  = Counter.builder("tickets_processed_total").tag("category","technical_support").register(registry);
        accountCounter    = Counter.builder("tickets_processed_total").tag("category","account_management").register(registry);
        generalCounter    = Counter.builder("tickets_processed_total").tag("category","general_inquiry").register(registry);
        escalationCounter = Counter.builder("tickets_processed_total").tag("category","escalation").register(registry);
        errorCounter      = Counter.builder("tickets_error_total").description("Total errors").register(registry);
        processingTimer   = Timer.builder("ticket_processing_duration_seconds")
            .publishPercentiles(0.5, 0.95, 0.99).register(registry);
        Gauge.builder("tickets_in_queue", ticketsInQueue, AtomicInteger::get).register(registry);
    }

    public void ticketEntered() { ticketsInQueue.incrementAndGet(); }

    public void ticketCompleted(String category, long ms) {
        ticketsInQueue.decrementAndGet();
        processingTimer.record(ms, java.util.concurrent.TimeUnit.MILLISECONDS);
        switch (category.toUpperCase()) {
            case "BILLING"            -> billingCounter.increment();
            case "TECHNICAL_SUPPORT"  -> technicalCounter.increment();
            case "ACCOUNT_MANAGEMENT" -> accountCounter.increment();
            case "ESCALATION"         -> escalationCounter.increment();
            default                   -> generalCounter.increment();
        }
    }

    public void ticketError() { ticketsInQueue.decrementAndGet(); errorCounter.increment(); }
}
