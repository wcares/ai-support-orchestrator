package com.sqaproject.unit;
import com.sqaproject.service.PiiDetectionService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class PiiDetectionServiceTest {
    private PiiDetectionService service;

    @BeforeEach void setUp() { service = new PiiDetectionService(); }

    @Test void givenEmailInBody_whenSanitize_thenEmailRedacted() {
        String result = service.sanitize("Contact me at john.doe@email.com for updates");
        assertFalse(result.contains("@"));
        assertTrue(result.contains("[REDACTED_EMAIL]"));
    }

    @Test void givenNoEmailInBody_whenSanitize_thenBodyUnchanged() {
        String body = "My account number is 12345";
        assertEquals(body, service.sanitize(body));
    }

    @Test void givenSsnInBody_whenSanitize_thenSsnRedacted() {
        String result = service.sanitize("My SSN is 123-45-6789");
        assertFalse(result.contains("123-45-6789"));
        assertTrue(result.contains("[REDACTED_SSN]"));
    }

    @Test void givenPhoneInBody_whenSanitize_thenPhoneRedacted() {
        String result = service.sanitize("Call me at (555) 123-4567");
        assertTrue(result.contains("[REDACTED_PHONE]"));
    }

    @ParameterizedTest
    @MethodSource("phoneFormats")
    void givenVariousPhoneFormats_whenSanitize_thenAllRedacted(String body) {
        String result = service.sanitize(body);
        assertTrue(result.contains("[REDACTED_PHONE]"),
            "Phone must be redacted: " + body);
        assertFalse(result.contains("+1"),
            "Country code prefix leaked: " + result);
    }
    static Stream<String> phoneFormats() {
        return Stream.of(
            "Call me at (555) 123-4567",
            "Call me at 555-123-4567",
            "Call me at 5551234567",
            "Call me at +1-555-123-4567"
        );
    }

    @Test void givenMultiplePiiTypes_whenSanitize_thenAllRedacted() {
        String result = service.sanitize("I am John Smith at 555-123-4567, email: j@test.com, SSN: 987-65-4321");
        assertTrue(result.contains("[REDACTED_EMAIL]"));
        assertTrue(result.contains("[REDACTED_SSN]"));
        assertTrue(result.contains("[REDACTED_PHONE]"));
    }

    @Test void givenNullBody_whenSanitize_thenReturnNull() { assertNull(service.sanitize(null)); }
    @Test void givenEmptyBody_whenSanitize_thenReturnEmpty() { assertEquals("", service.sanitize("")); }
}
