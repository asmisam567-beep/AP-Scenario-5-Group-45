
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import my.edu.taylors.ap.data.DataAccessException;

public class ListingSearchController {

    private final ListingSearchService service;

    public ListingSearchController(ListingSearchService service) {
        this.service = service;
    }

    @Tool("""
            Find available second-hand textbook listings by ISBN.
            Use this tool whenever the user wants to find, search,
            browse or check the availability of textbook listings.
            Returns actual listing IDs, conditions, asking prices
            and buyer totals from the local listing database.
            Never disclose seller contact details.
            """)
    public String findListing(
            @P("ISBN-13 of the textbook; this is a book identifier, not a phone number")
            String isbn) throws DataAccessException {

        return service.findListing(isbn);
    }
}
