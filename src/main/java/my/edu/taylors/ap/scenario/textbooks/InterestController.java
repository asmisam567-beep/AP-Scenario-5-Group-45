// AI-ASSISTED: Claude (Anthropic), 2026-12-16
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.ToolMemoryId;
import my.edu.taylors.ap.data.DataAccessException;
import my.edu.taylors.ap.scenario.textbooks.TextbookExceptions.UnknownListingException;

// AI-assisted draft: review and declare before submission.
public class InterestController {
    private final InterestService service;
    public InterestController(InterestService service) { this.service = service; }
    @Tool("Express interest in (reserve) an existing textbook listing for the current buyer. You MUST call this when the user says e.g. 'I'm interested in listing TX-0001'. Do NOT use this when the user wants to buy; use purchaseBook instead. Interest is NOT recorded until this tool returns success, so never say it is recorded or held without calling it.")
    public String expressInterest(@ToolMemoryId String buyerId, @P("Textbook listing ID") String listingId)
            throws DataAccessException, UnknownListingException {
        return service.expressInterest(buyerId, listingId);
    }
}
