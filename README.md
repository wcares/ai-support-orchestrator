# AI Customer Support Orchestrator — MSCS3254 Project 3

**Group 3** | Spring 2026 | Instructor: Firas Khasawneh
**Team:** Surya Yadav (Leader) · Shreeja Gudiseva · Shirish Maharjan

A Spring Boot middleware that intercepts customer support tickets, sanitizes PII, categorizes them through an LLM pipeline, and routes to the appropriate helpdesk queue.

---

## Quality Dashboard

This section mirrors the live operational dashboard of the system. All metrics below were captured during the 500-concurrent-request load test using Prometheus + Micrometer instrumentation.

### RED Metrics + Saturation (Prometheus Dashboard)

| KPI | Prometheus Query | Observed Value |
|-----|------------------|----------------|
| Ticket Rate (R) | `rate(tickets_processed_total[1m])` | 1173.7 req/sec at peak |
| Error Rate (E) | `rate(tickets_error_total[1m]) / rate(tickets_processed_total[1m]) * 100` | 0.00% |
| P95 Latency (D) | `histogram_quantile(0.95, ticket_processing_duration_seconds_bucket) * 1000` | 208 ms |
| Queue Depth (Saturation) | `tickets_in_queue` | 0 (all completed) |
| Total Tickets Processed | `sum(tickets_processed_total)` | 501 (500 load + 1 manual) |

**Prometheus UI Screenshot:**
![Prometheus Dashboard](docs/screenshots/prometheus-dashboard.png)

**Raw metrics endpoint screenshot (`/actuator/prometheus`):**
![Prometheus Raw Metrics](docs/screenshots/prometheus-raw.png)

### Test Suite Dashboard (Maven Surefire Report)

| Metric | Value |
|--------|-------|
| Total Tests | 16 |
| Passed | 16 |
| Failed (after fixes) | 0 |
| Pass Rate | 100% |
| Build Status | BUILD SUCCESS |

![Surefire HTML Report](docs/screenshots/surefire-report.png)

Generated via: `mvn surefire-report:report-only site:site -DgenerateReports=false` → `target/site/surefire-report.html`

### Defect & Risk Tracking Dashboard

Live endpoint: `GET http://localhost:8080/api/defects-report`

| Defect | Severity | Priority | Status | Linked Test |
|--------|----------|----------|--------|-------------|
| DEF-001 | Major | High | Closed | givenVariousPhoneFormats[Format 4] |
| DEF-002 | Critical | Critical | Closed | givenEscalationTicketWithPii |
| DEF-003 | Minor | Medium | Closed | givenMissingBody_thenReturnsBadRequest |

**Risk Register:**

| Risk ID | Risk | Mitigation |
|---------|------|------------|
| R-001 | LLM non-determinism | Mockito mocks with deterministic responses |
| R-002 | iFrame/Shadow DOM complexity in Selenium | Explicit iFrame switching with waits |
| R-003 | Team schedule conflicts | Backup role assignments |
| R-004 | PII regex false negatives | Comprehensive boundary test data |

![Defects Report Screenshot](docs/screenshots/defects-report.png)

### Cost of Quality Dashboard

Live endpoint: `GET http://localhost:8080/api/coq-report`

| Category | Hours | Cost | % of Total |
|----------|-------|------|-----------|
| Prevention | 18 | $630.00 | 48.5% |
| Appraisal | 14 | $490.00 | 37.7% |
| Internal Failure | 5.5 | $192.50 | 14.8% |
| External Failure (Actual) | 0 | $0.00 | 0.0% |
| **Total Actual CoQ** | **37.5** | **$1,312.50** | **100%** |
| External Failure (Hypothetical) | 34 | $6,190.00 | — |

![CoQ Report Screenshot](docs/screenshots/coq-report.png)

### Customer Satisfaction (Kan's Methods)

Live endpoint: `GET http://localhost:8080/api/satisfaction-report`

| Metric | Value |
|--------|-------|
| Total Respondents | 50 |
| Overall Mean Score | 4.26 / 5.00 |
| Customer Satisfaction Index (CSI) | 80.0% |
| Deployment Threshold (≥3.5 mean, ≥70% CSI) | MET |

![Satisfaction Report Screenshot](docs/screenshots/satisfaction-report.png)

### Go/No-Go Decision: **GO**

All checklist criteria passed. System approved for deployment.

---

## Test Execution Proof

### Initial Run (Bugs Present) — 3 Failures

![Tests Failing](docs/screenshots/mvn-test-FAIL.png)

### After Defect Resolution — All Passing

![Tests Passing](docs/screenshots/mvn-test-PASS.png)

### Git Commit History Showing Defect Lifecycle

![Git Log](docs/screenshots/git-log.png)

---

## Architecture

```
Customer → /support (HTML) → iFrame Chatbot → POST /api/tickets
                                               ↓
                                    TicketController
                                               ↓
                                TicketRoutingService
                                    ↓          ↓
                      PiiDetectionService  LlmApiClient (mocked)
                                    ↓
                                MetricsService → Prometheus
                                    ↓
                              Helpdesk Queue
```

---

## How to Run

```bash
# Run tests
mvn clean test

# Generate test dashboard
mvn surefire-report:report-only site:site -DgenerateReports=false

# Start the app
mvn spring-boot:run

# Run load test (in another terminal)
java load-test/LoadTest.java

# Start Prometheus (separate process)
prometheus --config.file=prometheus.yml
```

---

## Project Structure

- `src/main/java/com/sqaproject/` — Production code
- `src/test/java/com/sqaproject/` — JUnit + Mockito tests
- `load-test/` — 500-concurrent-request load test
- `docs/test-results/` — Captured mvn output and load test output
- `docs/screenshots/` — Dashboard screenshots
- `prometheus.yml` — Prometheus scrape config

---

## API Endpoints

| Endpoint | Purpose |
|----------|---------|
| `POST /api/tickets` | Submit a support ticket |
| `GET /api/health` | Health check |
| `GET /api/satisfaction-report` | Customer satisfaction metrics (Kan's) |
| `GET /api/coq-report` | Cost of Quality breakdown |
| `GET /api/defects-report` | Defects and risks tracking |
| `GET /actuator/prometheus` | Prometheus metrics scrape endpoint |

---

## License & Academic Notice

This project is submitted for MSCS3254 — Software Quality Assurance and Testing, Spring 2026. Code and documentation are original work of Group 3.
