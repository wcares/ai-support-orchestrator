package com.sqaproject.service;
import org.springframework.stereotype.Service;
import java.util.regex.Pattern;

@Service
public class PiiDetectionService {
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    private static final Pattern SSN_PATTERN =
        Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("(\\+1[\\s-]?)?(\\(?\\d{3}\\)?[\\s.\\-]?\\d{3}[\\s.\\-]?\\d{4})");
    private static final Pattern NAME_PATTERN =
        Pattern.compile("(?i)(my name is|i am|from)\\s+([A-Z][a-z]+ [A-Z][a-z]+)");

    public String sanitize(String body) {
        if (body == null || body.isEmpty()) return body;
        String s = body;
        s = EMAIL_PATTERN.matcher(s).replaceAll("[REDACTED_EMAIL]");
        s = SSN_PATTERN.matcher(s).replaceAll("[REDACTED_SSN]");
        s = PHONE_PATTERN.matcher(s).replaceAll("[REDACTED_PHONE]");
        s = NAME_PATTERN.matcher(s).replaceAll("$1 [REDACTED_NAME]");
        return s;
    }
}
