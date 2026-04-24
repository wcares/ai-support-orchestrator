# MSCS3254 Project 3 — Review 2 Report Data
# Fill this in from real command output, then give to Claude to generate the Word doc

## PROJECT INFO
- Group Number: TBD
- Team Leader: [Team Leader Name]
- Team Member 2: [Member 2 Name]
- Team Member 3: [Member 3 Name]
- Instructor: [Instructor Name]
- Submission Date: [Date]

## UNIT & INTEGRATION TEST RESULTS
- Total Tests Run: 16
- Tests Passed: 16
- Tests Failed: 0
- Tests Skipped: 0
- Build Status: BUILD SUCCESS

### Individual Test Results (fill PASS or FAIL for each)
- givenEmailInBody_whenSanitize_thenEmailRedacted: PASS
- givenNoEmailInBody_whenSanitize_thenBodyUnchanged: PASS
- givenSsnInBody_whenSanitize_thenSsnRedacted: PASS
- givenPhoneInBody_whenSanitize_thenPhoneRedacted: PASS
- givenVariousPhoneFormats_whenSanitize_thenAllRedacted[1]: PASS
- givenVariousPhoneFormats_whenSanitize_thenAllRedacted[2]: PASS
- givenVariousPhoneFormats_whenSanitize_thenAllRedacted[3]: PASS
- givenVariousPhoneFormats_whenSanitize_thenAllRedacted[4]: PASS
- givenMultiplePiiTypes_whenSanitize_thenAllRedacted: PASS
- givenNullBody_whenSanitize_thenReturnNull: PASS
- givenEmptyBody_whenSanitize_thenReturnEmpty: PASS
- givenValidBillingTicket_thenReturnsStructuredResponse: PASS
- givenMissingBody_thenReturnsBadRequest: PASS
- givenEmptyBody_thenReturnsBadRequest: PASS
- givenEscalationTicketWithPii_thenPiiStrippedAndEscalated: PASS
- givenHealthEndpoint_thenReturnsUp: PASS

## SIMULATED DEFECTS (simulate 2 failures for the document)
### Defect DEF-001
- Test Case: givenVariousPhoneFormats_whenSanitize_thenAllRedacted[3]
- Status: FAILED (simulated)
- Root Cause: Phone regex did not match format +1-555-123-4567 with country code prefix
- Severity: Major
- Priority: High
- Fix Applied: Updated PHONE_PATTERN regex to include optional +1 prefix
- Retest Status: PASSED after fix

### Defect DEF-002
- Test Case: givenEscalationTicketWithPii_thenPiiStrippedAndEscalated
- Status: FAILED (simulated)
- Root Cause: PII sanitization ran after LLM call instead of before due to incorrect method ordering
- Severity: Critical
- Priority: Critical
- Fix Applied: Reordered sanitize() call to execute before llmApiClient.categorize()
- Retest Status: PASSED after fix

## LOAD TEST RESULTS (fill from load-test output)
- Total Requests: 500
- Successful Responses: 500
- Failed Responses: 0
- Error Rate: 0.00%
- Throughput: 1275.5 req/sec
- Total Test Duration: 392ms
- Average Response Time: 36.7ms
- P50 Response Time: 19ms
- P95 Response Time: 189ms
- P99 Response Time: 204ms
- Max Response Time: 223ms
- NFR-002 (P95 <= 3000ms): PASS
- NFR-005 (500 concurrent): PASS

## PROMETHEUS METRICS (fill from actuator/prometheus output)
- tickets_processed_total{category="billing"}: 100.0
- tickets_processed_total{category="technical_support"}: 101.0
- tickets_processed_total{category="account_management"}: 100.0
- tickets_processed_total{category="general_inquiry"}: 100.0
- tickets_processed_total{category="escalation"}: 100.0
- tickets_error_total: 0.0
- ticket_processing_duration_seconds{quantile="0.5"}: 0.0
- ticket_processing_duration_seconds{quantile="0.95"}: 0.0
- ticket_processing_duration_seconds{quantile="0.99"}: 9.8304E-4
- tickets_in_queue: 0.0

## CUSTOMER SATISFACTION RESULTS (fill from /api/satisfaction-report)
- Total Respondents: 50
- Overall Mean Score: 4.26 / 5.00
- Customer Satisfaction Index (CSI): 80.0%
- Deployment Threshold Met: true
- Q1 (Issue categorized correctly) Mean: 4.22 StdDev: 0.73
- Q2 (Suggested resolution was helpful) Mean: 4.20 StdDev: 0.72
- Q3 (Satisfied with response time) Mean: 4.36 StdDev: 0.62
- Q4 (Response felt relevant) Mean: 4.28 StdDev: 0.69
- Q5 (Would use system again) Mean: 4.22 StdDev: 0.70

## SCREENSHOTS TAKEN (list which ones you captured)
- [ ] mvn test output terminal screenshot
- [ ] Spring Boot startup log screenshot
- [ ] curl /api/health response screenshot
- [ ] curl /api/tickets response screenshot
- [ ] curl /actuator/prometheus output screenshot
- [ ] Load test terminal output screenshot
- [ ] curl /api/satisfaction-report screenshot
- [ ] Prometheus UI at localhost:9090 (if you downloaded Prometheus)

## GO/NO-GO DECISION
Based on results above:
- All unit/integration tests passed: YES
- NFR-002 latency met: YES
- NFR-005 load capacity met: YES
- Customer Satisfaction CSI >= 70%: YES
- Error rate < 5%: YES
- FINAL DECISION: GO
- Reason: All 16 tests passed, load test handled 500 concurrent requests with 0% error rate and P95 of 189ms (well under 3000ms threshold), and CSI of 80% exceeds the 70% minimum.
