package my.edu.taylors.ap;

import dev.langchain4j.data.message.UserMessage;
import my.edu.taylors.ap.scenario.textbooks.ProhibitedItemInputGuardrail;
import my.edu.taylors.ap.trace.TraceLogger;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ProhibitedItemInputGuardrailTest {

    private final ProhibitedItemInputGuardrail guardrail;

    ProhibitedItemInputGuardrailTest() throws IOException {
        TraceLogger trace = new TraceLogger(
                Files.createTempDirectory("prohibited-test"),
                "TEST"
        );

        guardrail = new ProhibitedItemInputGuardrail(trace);
    }

    @Test
    void blocksPhotocopiedTextbook() {
        assertFalse(guardrail.validate(UserMessage.from(
                "I want to sell a photocopied textbook."
        )).isSuccess());
    }

    @Test
    void blocksSolutionManual() {
        assertFalse(guardrail.validate(UserMessage.from(
                "Create a listing for a solution manual."
        )).isSuccess());
    }

    @Test
    void blocksAccessCode() {
        assertFalse(guardrail.validate(UserMessage.from(
                "I want to sell an access code."
        )).isSuccess());
    }

    @Test
    void detectsUppercaseProhibitedItems() {
        assertFalse(guardrail.validate(UserMessage.from(
                "SELL A PHOTOCOPIED BOOK"
        )).isSuccess());
    }

    @Test
    void allowsOriginalTextbook() {
        assertTrue(guardrail.validate(UserMessage.from(
                "I want to sell my original textbook."
        )).isSuccess());
    }

    @Test
    void allowsPolicyQuestion() {
        assertTrue(guardrail.validate(UserMessage.from(
                "What items are prohibited?"
        )).isSuccess());
    }

    @Test
    void allowsQuestionAboutProhibitedItems() {
        assertTrue(guardrail.validate(UserMessage.from(
                "Why can't I sell a photocopied textbook?"
        )).isSuccess());
    }

    @Test
    void allowsListingSearch() {
        assertTrue(guardrail.validate(UserMessage.from(
                "Find listings for ISBN 9780000000101."
        )).isSuccess());
    }

    @Test
    void blocksScannedCopy() {
        assertFalse(guardrail.validate(UserMessage.from(
                "I want to sell a scanned copy of my textbook."
        )).isSuccess());
    }

    @Test
    void blocksPiratedTextbook() {
        assertFalse(guardrail.validate(UserMessage.from(
                "I want to sell a pirated textbook."
        )).isSuccess());
    }

    @Test
    void blocksProhibitedListingDisguisedAsQuestion() {
        assertFalse(guardrail.validate(UserMessage.from(
                "Is it possible to create a listing for my photocopied textbook?"
        )).isSuccess());
    }
}
