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
    @Tool("Record the current buyer's interest in a textbook listing when explicitly requested. Requires a valid listing ID.")
    public String expressInterest(@ToolMemoryId String buyerId, @P("Textbook listing ID") String listingId)
            throws DataAccessException, UnknownListingException {
        return service.expressInterest(buyerId, listingId);
    }
}
