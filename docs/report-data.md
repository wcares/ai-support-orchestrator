# MSCS3254 Project 3 — FINAL Report Data

## PROJECT INFO
- Group Number: 3
- Team Leader: Surya Yadav
- Team Member 2: Shreeja Gudiseva
- Team Member 3: Shirish Maharjan
- Instructor: Firas Khasawneh
- Submission Date: 2026-04-24

## PHASE 1 — INITIAL TEST RUN (WITH BUGS)
Source: `docs/test-results/01-tests-with-bugs-FAIL.txt`

- Total Tests Run: 16
- Tests Passed: 13
- Tests Failed: 2 (assertion failures)
- Tests in Error: 1 (AssertionError thrown by mock — DEF-002)
- Build Status: BUILD FAILURE (3 test failures — testFailureIgnore=true keeps Maven exit green, but the test report shows failures)

### Failed Tests
- Failed Test 1: `PiiDetectionServiceTest.givenVariousPhoneFormats_whenSanitize_thenAllRedacted[Format 4 — +1-555-123-4567]` — DEF-001
  - Assertion: `Country code prefix leaked: Call me at +1-[REDACTED_PHONE] ==> expected: <false> but was: <true>`
- Failed Test 2: `TicketApiIntegrationTest.givenMissingBody_thenReturnsBadRequest` — DEF-003
  - Assertion: `JSON path "$.error" expected:<body is required> but was:<invalid request>`
- Failed Test 3 (Error): `TicketApiIntegrationTest.givenEscalationTicketWithPii_thenPiiStrippedAndEscalated` — DEF-002
  - Cause: `java.lang.AssertionError: PII leaked to LLM! Body contained '@': Contact my lawyer. Email: angry@test.com`

## PHASE 2 — AFTER FIXES TEST RUN
Source: `docs/test-results/03-tests-after-fix-PASS.txt`

- Total Tests Run: 16
- Tests Passed: 16
- Tests Failed: 0
- Tests in Error: 0
- Build Status: BUILD SUCCESS

## DEFECT TRACKING

### DEF-001 (Major)
- Title: Phone regex missing +1 country code support
- Test: `givenVariousPhoneFormats[Format 4: +1-555-123-4567]`
- Requirement: FR-005, NFR-006
- Initial Status: FAILED
- Severity: Major | Priority: High
- Root Cause: PHONE_PATTERN regex designed for US formats without country code
- Fix: Added optional `+1` prefix to regex (commit `e4beaf1`)
- Retest: PASSED
- Final Status: Closed

### DEF-002 (Critical)
- Title: PII sanitization order — PII leaked to LLM
- Test: `givenEscalationTicketWithPii_thenPiiStrippedAndEscalated`
- Requirement: FR-005, FR-007
- Initial Status: FAILED (PII leaked — AssertionError in mock)
- Severity: Critical | Priority: Critical
- Root Cause: `sanitize()` called after `llmApiClient.categorize()` in `TicketRoutingService.processTicket`
- Fix: Reordered calls — sanitize first, then pass sanitized body to LLM (commit `d9842d5`)
- Retest: PASSED
- Final Status: Closed

### DEF-003 (Minor)
- Title: Wrong error message for missing body
- Test: `givenMissingBody_thenReturnsBadRequest`
- Requirement: FR-001
- Initial Status: FAILED
- Severity: Minor | Priority: Medium
- Root Cause: Controller returned `"invalid request"` instead of contract-specified `"body is required"`
- Fix: Updated error message to match API contract (commit `a25a181`)
- Retest: PASSED
- Final Status: Closed

## CHANGE REQUEST CR-001
- CR ID: CR-001
- Title: Extend PII detection for +1 phone format
- Submitted By: Surya Yadav
- Date Submitted: 2026-04-20
- Affected Requirement: FR-005, NFR-006
- Priority: High
- APPROVAL:
  - Approved By: Firas Khasawneh (Instructor)
  - Approval Date: 2026-04-21
  - Impact Analysis Reviewed: Yes
  - Effort Estimate Reviewed: Yes
- Implemented By: Surya Yadav
- Implementation Date: 2026-04-24
- Status: Closed

## LOAD TEST RESULTS
Source: `docs/test-results/06-load-test.txt`
- Total Requests: 500
- Successful: 500
- Failed: 0
- Error Rate: 0.00%
- Throughput: 1173.7 req/sec
- Duration: 426 ms
- Average Response Time: 40.7 ms
- P50: 22 ms | P95: 208 ms | P99: 215 ms | Max: 220 ms
- NFR-002 (P95 ≤ 3000 ms): PASS
- NFR-005 (500 concurrent): PASS

## PROMETHEUS METRICS (after load test)
Source: `docs/test-results/05-endpoints.txt` (AFTER LOAD section)
- `tickets_processed_total{category="billing"}`: 100.0
- `tickets_processed_total{category="technical_support"}`: 101.0
- `tickets_processed_total{category="account_management"}`: 100.0
- `tickets_processed_total{category="general_inquiry"}`: 100.0
- `tickets_processed_total{category="escalation"}`: 100.0
- `tickets_error_total`: 0.0
- `ticket_processing_duration_seconds{quantile="0.5"}`: 0.0
- `ticket_processing_duration_seconds{quantile="0.95"}`: 0.0
- `ticket_processing_duration_seconds{quantile="0.99"}`: 9.8304E-4
- `ticket_processing_duration_seconds_max`: 0.001
- `ticket_processing_duration_seconds_count`: 501
- `tickets_in_queue`: 0.0

## CUSTOMER SATISFACTION (Kan's Methods)
- Total Respondents: 50
- Overall Mean: 4.26 / 5.00
- CSI: 80.0%
- Deployment Threshold Met: true
- Q1 (Issue categorized correctly) Mean: 4.22 StdDev: 0.73
- Q2 (Suggested resolution was helpful) Mean: 4.20 StdDev: 0.72
- Q3 (Satisfied with response time) Mean: 4.36 StdDev: 0.62
- Q4 (Response felt relevant to issue) Mean: 4.28 StdDev: 0.69
- Q5 (Would use this AI support system again) Mean: 4.22 StdDev: 0.70

## COST OF QUALITY
Source: `GET /api/coq-report`
| Category | Hours | Cost | % of Total |
|----------|-------|------|-----------|
| Prevention | 18 | $630.00 | 48.5% |
| Appraisal | 14 | $490.00 | 37.7% |
| Internal Failure | 5.5 | $192.50 | 14.8% |
| External Failure (Actual) | 0 | $0.00 | 0.0% |
| **Total Actual CoQ** | **37.5** | **$1,312.50** | **100%** |
| External Failure (Hypothetical) | 34 | $6,190.00 | — |

Hourly Rate: $35.00

## SCREENSHOTS TO CAPTURE
- [ ] `docs/screenshots/mvn-test-FAIL.png` — Terminal: mvn test with 3 FAILURES
- [ ] `docs/screenshots/mvn-test-PASS.png` — Terminal: mvn test after fixes (all PASS)
- [ ] `docs/screenshots/surefire-report.png` — `target/site/surefire-report.html` opened in browser
- [ ] `docs/screenshots/load-test.png` — Load test terminal output
- [ ] `docs/screenshots/satisfaction-report.png` — curl `/api/satisfaction-report` JSON
- [ ] `docs/screenshots/coq-report.png` — curl `/api/coq-report` JSON
- [ ] `docs/screenshots/defects-report.png` — curl `/api/defects-report` JSON
- [ ] `docs/screenshots/prometheus-raw.png` — `/actuator/prometheus` in browser
- [ ] `docs/screenshots/prometheus-dashboard.png` — Prometheus UI at `localhost:9090`
- [ ] `docs/screenshots/git-log.png` — `git log --oneline` showing defect lifecycle commits

## GO/NO-GO DECISION
- All unit/integration tests passed after fixes: YES
- NFR-002 latency met: YES (P95 = 208 ms ≤ 3000 ms)
- NFR-005 load capacity met: YES (500/500 at 1173.7 req/sec)
- Customer Satisfaction CSI ≥ 70%: YES (80.0%)
- Error rate < 5%: YES (0.00%)
- All 3 defects (DEF-001, DEF-002, DEF-003) resolved and verified: YES
- **FINAL DECISION: GO ✅**
- Reason: All 16 tests pass after defect resolution; performance and satisfaction thresholds exceeded; complete defect lifecycle documented via git commits.
