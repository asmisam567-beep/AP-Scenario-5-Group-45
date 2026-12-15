// AI-ASSISTED: Claude (Anthropic), 2026-12-14
package my.edu.taylors.ap.rag;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.ContentMetadata;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import my.edu.taylors.ap.trace.TraceLogger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * B2 evidence: wraps the real retriever (decorator pattern). Each search runs exactly as before,
 * then the query and every retrieved chunk (source file, score, short snippet) are written to the
 * trace as one "rag.retrieve" event. The chunks are returned unchanged.
 */
public class LoggingRetriever implements ContentRetriever {
    static final String QUILLMARK = "generated";

    /** How many characters of each chunk to keep in the trace, so lines stay readable. */
    static final int SNIPPET_CHARS = 80;

    private final ContentRetriever inner;
    private final TraceLogger trace;

    public LoggingRetriever(ContentRetriever inner, TraceLogger trace) {
        this.inner = inner;
        this.trace = trace;
    }

    @Override
    public List<Content> retrieve(Query query) {
        List<Content> results = inner.retrieve(query);   // the real search

        List<Map<String, Object>> chunks = new ArrayList<>();
        for (Content c : results) {
            Map<String, Object> chunk = new LinkedHashMap<>();
            chunk.put("file", c.textSegment().metadata().getString("file_name"));
            chunk.put("score", round(c.metadata().get(ContentMetadata.SCORE)));
            chunk.put("snippet", snippet(c.textSegment().text()));
            chunks.add(chunk);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("query", query.text());
        data.put("count", results.size());
        data.put("chunks", chunks);
        trace.log("rag.retrieve", data);

        return results;                                   // hand back the same chunks
    }

    /** Scores to 3 decimal places; leaves anything that is not a number as it is. */
    static Object round(Object score) {
        if (score instanceof Number n) {
            return Math.round(n.doubleValue() * 1000) / 1000.0;
        }
        return score;
    }

    /** First SNIPPET_CHARS characters on one line. */
    static String snippet(String text) {
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() <= SNIPPET_CHARS ? oneLine : oneLine.substring(0, SNIPPET_CHARS) + "...";
    }
}
