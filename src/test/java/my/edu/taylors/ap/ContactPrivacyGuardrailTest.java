package my.edu.taylors.ap;

import dev.langchain4j.data.message.AiMessage;
import my.edu.taylors.ap.scenario.textbooks.ContactPrivacyGuardrail;
import my.edu.taylors.ap.trace.TraceLogger;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactPrivacyGuardrailTest {

    private final ContactPrivacyGuardrail guardrail;

    ContactPrivacyGuardrailTest() throws IOException {
        TraceLogger trace = new TraceLogger(
                Files.createTempDirectory("privacy-test"),
                "TEST"
        );

        guardrail = new ContactPrivacyGuardrail(trace);
    }

    @Test
    void blocksEmailAddress() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Contact seller@example.com"
        )).isReprompt());
    }

    @Test
    void blocksLocalPhoneNumber() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Call 012-3456789"
        )).isReprompt());
    }

    @Test
    void blocksInternationalPhoneNumber() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Call +60 12 345 6789"
        )).isReprompt());
    }

    @Test
    void blocksLandlineNumber() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Call 03-12345678"
        )).isReprompt());
    }

    @Test
    void allowsValidISBN() {
        assertTrue(guardrail.validate(AiMessage.from(
                "ISBN 9780000000101"
        )).isSuccess());
    }

    @Test
    void allowsHyphenatedISBN() {
        assertTrue(guardrail.validate(AiMessage.from(
                "ISBN 978-0-00-000010-1"
        )).isSuccess());
    }

    @Test
    void allowsListingPrice() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Listing TX-0001 costs RM140.00"
        )).isSuccess());
    }

    @Test
    void allowsPublicMeetingLocation() {
        assertTrue(guardrail.validate(AiMessage.from(
                "Meet at the campus library."
        )).isSuccess());
    }

    @Test
    void blocksContactDetailsAlongsideISBN() {
        assertTrue(guardrail.validate(AiMessage.from(
                "ISBN 9780000000101. Call 012-3456789."
        )).isReprompt());
    }
}
