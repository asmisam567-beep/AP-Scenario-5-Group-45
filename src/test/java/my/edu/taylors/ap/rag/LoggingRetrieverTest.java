// AI-ASSISTED: Claude (Anthropic), 2026-12-14
package my.edu.taylors.ap.rag;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.ContentMetadata;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import my.edu.taylors.ap.trace.TraceLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoggingRetrieverTest {
    static final String QUILLMARK = "generated";

    @TempDir Path dir;

    private static Content chunk(String text, String file, double score) {
        return Content.from(TextSegment.from(text, Metadata.from("file_name", file)),
                Map.of(ContentMetadata.SCORE, score));
    }

    @Test
    void returnsTheSameChunksAndLogsQueryFileAndScore() throws Exception {
        List<Content> fake = List.of(
                chunk("Meet-ups happen only at the Library Level 1 Book Swap Corner.", "exchange-rules.md", 0.8123),
                chunk("Personal contact details are never shared.", "buyer-faq.md", 0.7));
        ContentRetriever inner = q -> fake;
        TraceLogger trace = new TraceLogger(dir, "TEST");
        List<String> lines = new ArrayList<>();
        trace.addObserver(lines::add);

        List<Content> result = new LoggingRetriever(inner, trace).retrieve(Query.from("where do we meet?"));

        assertSame(fake, result, "chunks must be passed on unchanged");
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("rag.retrieve"));
        String file = Files.readString(trace.currentFile());
        assertTrue(file.contains("\"type\":\"rag.retrieve\""));
        assertTrue(file.contains("\"query\":\"where do we meet?\""));
        assertTrue(file.contains("\"file\":\"exchange-rules.md\""));
        assertTrue(file.contains("\"score\":0.812"));
    }

    @Test
    void noMatchesStillLogsAnEmptyList() throws Exception {
        TraceLogger trace = new TraceLogger(dir, "TEST");
        List<Content> result = new LoggingRetriever(q -> List.of(), trace).retrieve(Query.from("find java books"));

        assertTrue(result.isEmpty());
        String file = Files.readString(trace.currentFile());
        assertTrue(file.contains("\"count\":0"));
        assertTrue(file.contains("\"chunks\":[]"));
    }

    @Test
    void snippetIsOneLineAndShortened() {
        assertEquals("a b c", LoggingRetriever.snippet("a\n b\t\tc "));
        String longText = "x".repeat(200);
        assertEquals(LoggingRetriever.SNIPPET_CHARS + 3, LoggingRetriever.snippet(longText).length());
    }
}
