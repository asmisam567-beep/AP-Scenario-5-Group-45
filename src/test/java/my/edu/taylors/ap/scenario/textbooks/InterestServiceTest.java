package my.edu.taylors.ap.scenario.textbooks;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import my.edu.taylors.ap.data.JsonStore;
import my.edu.taylors.ap.scenario.textbooks.TextbookExceptions.UnknownListingException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
// AI-assisted draft tests; results must be obtained by running Maven.
class InterestServiceTest {
    @TempDir Path tempDir;
    JsonStore<Interest> interests;
    InterestService service;
    @BeforeEach void setup() throws Exception {
        var listings = JsonStore.of(tempDir.resolve("listings.json"), Listing.class);
        interests = JsonStore.of(tempDir.resolve("interests.json"), Interest.class);
        listings.append(new Listing("TX-0001", "1234567890", "STU-100", null, null, "B", 14000, null));
        service = new InterestService(listings, interests);
    }
    @Test void valid() throws Exception {
        assertTrue(service.expressInterest("STU-201", "TX-0001").contains("successfully"));
        assertEquals(new Interest("TX-0001", "STU-201"), interests.findAll().get(0));
    }
    @Test void invalid() throws Exception {
        assertThrows(UnknownListingException.class, () -> service.expressInterest("STU-201", "INVALID"));
        assertTrue(interests.findAll().isEmpty());
    }
    @Test void duplicate() throws Exception {
        service.expressInterest("STU-201", "TX-0001");
        service.expressInterest("STU-201", "TX-0001");
        assertEquals(1, interests.findAll().size());
    }
    @Test void ownListing() throws Exception {
        service.expressInterest("STU-100", "TX-0001");
        assertTrue(interests.findAll().isEmpty());
    }
    @Test void invalidBuyer() throws Exception {
        service.expressInterest("", "TX-0001");
        assertTrue(interests.findAll().isEmpty());
    }
    @Test void caseInsensitive() throws Exception {
        service.expressInterest("STU-201", "tx-0001");
        assertEquals(new Interest("TX-0001", "STU-201"), interests.findAll().get(0));
    }
}
