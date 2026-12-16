// AI-ASSISTED: Claude (Anthropic), 2026-12-16
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import my.edu.taylors.ap.data.DataAccessException;
import my.edu.taylors.ap.scenario.common.RuleViolationException;

public class ListingCreationController {
    private final ListingCreationService service;

    public ListingCreationController(ListingCreationService service) {
        this.service = service;
    }

    @Tool("ORIGINAL SCENARIO OPERATION – Create and persist a textbook listing for the signed-in seller only after validating the T2 price cap and T4 condition-D disclosure. Returns the new listing ID. You MUST call this every time the user wants to sell or list a book, even if the price looks too high. The listing does NOT exist until this tool returns its ID, so never say it was created without calling it. If the price or condition is missing, ask for it; never guess.")
    public String createListing(@ToolMemoryId String sellerId,
                                @P("ISBN-13 of the textbook; this is a book identifier, not a phone number") String isbn,
                                @P("condition grade A, B, C or D") String condition,
                                @P("asking price in ringgit, e.g. 45.00") String askingPriceRm,
                                @P("defects description; required and non-empty for condition D") String defects)
            throws RuleViolationException, DataAccessException {
        return service.createListing(sellerId, isbn, condition, askingPriceRm, defects);
    }
}
