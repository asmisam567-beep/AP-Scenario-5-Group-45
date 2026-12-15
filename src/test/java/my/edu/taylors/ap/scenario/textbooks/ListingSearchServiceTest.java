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

import static org.junit.jupiter.api.Assertions.*;

class ListingSearchServiceTest {

    @TempDir
    Path tempDir;

    private ListingSearchService service;

    @BeforeEach
    void setUp() throws Exception {

        TextbookRules rules =
                new TextbookRules(9, 20, 500, 4);

        Clock clock = Clock.fixed(
                Instant.parse("2026-01-01T00:00:00Z"),
                ZoneOffset.UTC
        );

        Book book = new Book(
                "1234567890",
                "Test Textbook",
                1,
                2024,
                10000,
                "9876543210"
        );

        TextbookService textbooks =
                new TextbookService(
                        List.of(book), rules, clock
                );

        JsonStore<Listing> listings =
                JsonStore.of(
                        tempDir.resolve("listings.json"),
                        Listing.class
                );

        ListingCreationService creationService =
                new ListingCreationService(textbooks, listings);

        creationService.createListing(
                "STU-201",
                "1234567890",
                "B",
                "60.00",
                null
        );

        creationService.createListing(
                "STU-202",
                "1234567890",
                "B",
                "50.00",
                null
        );

        service = new ListingSearchService(
                textbooks, listings
        );
    }

    @Test
    void findsMatchingListings() throws Exception {

        String result = service.findListing("1234567890");

        assertTrue(result.contains("TX-0001"));
        assertTrue(result.contains("TX-0002"));
    }

    @Test
    void sortsListingsByLowestPrice() throws Exception {

        String result = service.findListing("1234567890");

        assertTrue(result.contains("TX-0001"));
        assertTrue(result.contains("TX-0002"));

        assertTrue(
                result.indexOf("TX-0002")
                        < result.indexOf("TX-0001")
        );
    }

    @Test
    void calculatesBuyerTotalCorrectly() throws Exception {

        String result = service.findListing("1234567890");

        assertTrue(result.contains("62.40"));
        assertTrue(result.contains("52.00"));
    }

    @Test
    void handlesIsbnWithHyphens() throws Exception {

        assertEquals(
                service.findListing("1234567890"),
                service.findListing("123-456-7890")
        );
    }

    @Test
    void handlesIsbnWithSpaces() throws Exception {

        assertEquals(
                service.findListing("1234567890"),
                service.findListing("123 456 7890")
        );
    }

    @Test
    void handlesUnknownIsbn() throws Exception {

        String result = service.findListing("9999999999");

        assertTrue(result.contains("No listings"));
    }

    @Test
    void handlesBlankIsbn() throws Exception {

        assertEquals(
                "Please provide an ISBN.",
                service.findListing("")
        );
    }

    @Test
    void handlesNullIsbn() throws Exception {

        assertEquals(
                "Please provide an ISBN.",
                service.findListing(null)
        );
    }

    @Test
    void doesNotExposeSellerIdentity() throws Exception {

        String result = service.findListing("1234567890");

        assertFalse(result.contains("STU-201"));
        assertFalse(result.contains("STU-202"));
    }
}
