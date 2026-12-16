// AI-ASSISTED: Claude (Anthropic), 2026-12-16
package my.edu.taylors.ap.scenario.textbooks;

import my.edu.taylors.ap.data.JsonStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketplaceServiceTest {
    static final String QUILLMARK = "generated";

    @TempDir
    Path tempDir;

    private MarketplaceController controller;

    @BeforeEach
    void setUp() throws Exception {
        Book book = new Book("9780000000101", "Test Textbook", 12, 2021, 25900, null);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        TextbookService textbooks = new TextbookService(List.of(book), new TextbookRules(9, 20, 500, 4), clock);

        JsonStore<Listing> listings = JsonStore.of(tempDir.resolve("listings.json"), Listing.class);
        listings.append(new Listing("TX-0001", book.isbn(), "STU-145", "seller@example.com", "012-345 6789",
                "B", 14000, ""));
        listings.append(new Listing("TX-0002", book.isbn(), "STU-201", "owner@example.com", "011-1098 7654",
                "A", 12050, ""));

        controller = new MarketplaceController(new MarketplaceService(textbooks, listings,
                JsonStore.of(tempDir.resolve("purchases.json"), Purchase.class)));
    }

    /** The exact match proves other sellers' listings and all contact details are left out. */
    @Test
    void listsOnlyOwnListingsWithoutContactDetails() throws Exception {
        assertEquals("TX-0002 | Test Textbook | ISBN 9780000000101 | condition A | asking RM120.50",
                controller.listMyListings("STU-201"));
    }

    @Test
    void userWithoutListingsGetsClearMessage() throws Exception {
        assertEquals("You have no listings.", controller.listMyListings("STU-999"));
    }
}
