// AI-ASSISTED: Claude (Anthropic), 2026-11-29
package my.edu.taylors.ap.scenario.textbooks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookSearchServiceTest {
    static final String QUILLMARK = "generated";

    private BookSearchService search;

    @BeforeEach
    void setUp() {
        // A small catalogue copied from books.json
        List<Book> books = List.of(
                new Book("9780000000101", "Introduction to Java Programming and Data Structures", 12, 2021, 25900,
                        null),
                new Book("9780000000095", "Introduction to Java Programming and Data Structures", 11, 2018, 23900,
                        "9780000000101"),
                new Book("9780000000200", "Java: The Complete Reference", 13, 2024, 21500, null),
                new Book("9780000000408", "Database Systems: A Practical Approach", 6, 2019, 27900, null));
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        TextbookService textbooks = new TextbookService(books, new TextbookRules(9, 20, 500, 4), clock);
        search = new BookSearchService(textbooks);
    }

    @Test
    void singleWordFindsAllMatchingTitles() {
        String result = search.searchBooks("java");
        assertTrue(result.contains("978-0-00-000010-1"));
        assertTrue(result.contains("978-0-00-000020-0"));
        assertFalse(result.contains("Database"));
    }

    @Test
    void searchIsCaseInsensitive() {
        assertTrue(search.searchBooks("JAVA").contains("978-0-00-000010-1"));
    }

    @Test
    void wordsCanBeInAnyOrder() {
        String result = search.searchBooks("java data structures");
        assertTrue(result.contains("978-0-00-000010-1"));
        assertTrue(result.contains("978-0-00-000009-5"));
    }

    @Test
    void phraseThatFailedWithExactMatchingNowWorks() {
        // Real query from the 27 Nov trace that returned "No books match" with the old
        // code
        assertTrue(search.searchBooks("Introduction to Programming").contains("978-0-00-000010-1"));
    }

    @Test
    void bareIsbnFindsOnlyThatBook() {
        String result = search.searchBooks("9780000000101");
        assertTrue(result.contains("978-0-00-000010-1"));
        assertFalse(result.contains("978-0-00-000009-5"));
    }

    @Test
    void hyphenatedIsbnIsAccepted() {
        assertTrue(search.searchBooks("978-0-00-000010-1").contains("978-0-00-000010-1"));
    }

    @Test
    void outputShowsIsbnWithHyphensNotBare() {
        String result = search.searchBooks("9780000000101");
        assertFalse(result.contains("9780000000101"));
    }

    @Test
    void supersededBookIsMarked() {
        String result = search.searchBooks("9780000000095");
        assertTrue(result.contains("[superseded]"));
    }

    @Test
    void blankInputAsksForAKeyword() {
        assertTrue(search.searchBooks("   ").startsWith("Please give"));
        assertTrue(search.searchBooks(null).startsWith("Please give"));
    }

    @Test
    void unknownTitleReportsNoMatch() {
        assertTrue(search.searchBooks("underwater basket weaving").startsWith("No books match"));
    }

    @Test
    void formatIsbnLeavesNonIsbnTextUnchanged() {
        assertEquals("978-0-00-000010-1", BookSearchService.formatIsbn("9780000000101"));
        assertEquals("12345", BookSearchService.formatIsbn("12345"));
    }
}