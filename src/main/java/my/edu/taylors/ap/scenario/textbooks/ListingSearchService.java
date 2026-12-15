
package my.edu.taylors.ap.scenario.textbooks;

import my.edu.taylors.ap.data.DataAccessException;
import my.edu.taylors.ap.data.JsonStore;
import my.edu.taylors.ap.scenario.common.Money;

import java.util.List;
import java.util.Comparator;

public class ListingSearchService {

    private final TextbookService textbooks;
    private final JsonStore<Listing> listings;

    public ListingSearchService(TextbookService textbooks,
                                JsonStore<Listing> listings) {
        this.textbooks = textbooks;
        this.listings = listings;
    }

    public String findListing(String isbn)
            throws DataAccessException {

        // 1. Validate user input
        if (isbn == null || isbn.isBlank()) {
            return "Please provide an ISBN.";
        }

        // 2. Normalize ISBN
        String cleanIsbn = isbn.replaceAll("[-\\s]", "");

        // 3. Search existing listings
        List<Listing> results = listings.findAll()
                .stream()
                .filter(l -> cleanIsbn.equals(l.isbn()))
                .sorted(Comparator.comparingLong(Listing::askingSen))
                .toList();

        // 4. Handle no matching results
        if (results.isEmpty()) {
            return "No listings found for ISBN " + isbn + ".";
        }

        // 5. Format matching listings
        StringBuilder output = new StringBuilder();

        for (Listing listing : results) {

            output.append("Listing ID: ")
                    .append(listing.listingId())
                    .append("\n");

            output.append("Condition: ")
                    .append(listing.condition())
                    .append("\n");

            output.append("Asking Price: ")
                    .append(Money.rm(listing.askingSen()))
                    .append("\n");

            output.append("Buyer Total: ")
                    .append(Money.rm(
                            textbooks.buyerTotalSen(listing.askingSen())))
                    .append("\n");

            output.append("\n");
        }

        return output.toString().trim();
    }
}
