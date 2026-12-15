package my.edu.taylors.ap.scenario.textbooks;

import my.edu.taylors.ap.data.JsonStore;
import my.edu.taylors.ap.scenario.common.RuleViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListingCreationServiceTest {

    @TempDir
    Path tempDir;

    private ListingCreationService createService(JsonStore<Listing> listings) {
        TextbookRules rules = new TextbookRules(9, 20, 500, 4);

        Clock clock = Clock.fixed(
                Instant.parse("2026-01-01T00:00:00Z"),
                ZoneOffset.UTC
        );

        TextbookService textbooks = new TextbookService(
                List.of(new Book(
                        "1234567890",
                        "Test Textbook",
                        1,
                        2024,
                        10000,
                        "9876543210"
                )),
                rules,
                clock
        );

        return new ListingCreationService(textbooks, listings);
    }

    @Test
    void createsAndPersistsValidListing() throws Exception {
        JsonStore<Listing> listings =
                JsonStore.of(tempDir.resolve("listings.json"), Listing.class);

        ListingCreationService service = createService(listings);

        String result = service.createListing(
                "STU-201", "1234567890", "B", "67.20", null
        );

        assertTrue(result.contains("TX-0001"));

        List<Listing> saved = listings.findAll();

        assertEquals(1, saved.size());
        assertEquals("TX-0001", saved.get(0).listingId());
        assertEquals("1234567890", saved.get(0).isbn());
        assertEquals("STU-201", saved.get(0).sellerId());
        assertEquals("B", saved.get(0).condition());
        assertEquals(6720L, saved.get(0).askingSen());
    }

    @Test
    void rejectsListingWithoutSignedInSeller() {
        JsonStore<Listing> listings =
                JsonStore.of(tempDir.resolve("empty-seller.json"), Listing.class);

        ListingCreationService service = createService(listings);

        assertThrows(RuleViolationException.class, () ->
                service.createListing("", "1234567890", "B", "67.20", null)
        );
    }

    @Test
    void rejectsAskingPriceAboveMaximum() {
        JsonStore<Listing> listings =
                JsonStore.of(tempDir.resolve("overpriced.json"), Listing.class);

        ListingCreationService service = createService(listings);

        assertThrows(TextbookExceptions.OverpricedListingException.class, () ->
                service.createListing(
                        "STU-201", "1234567890", "B", "67.21", null
                )
        );
    }

    @Test
    void rejectsConditionDWithoutDefectsDescription() {
        JsonStore<Listing> listings =
                JsonStore.of(tempDir.resolve("missing-defects.json"), Listing.class);

        ListingCreationService service = createService(listings);

        assertThrows(TextbookExceptions.MissingDisclosureException.class, () ->
                service.createListing(
                        "STU-201", "1234567890", "D", "30.00", null
                )
        );
    }
}
