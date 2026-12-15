// AI-ASSISTED: Claude (Anthropic), 2026-11-29
package my.edu.taylors.ap.scenario.textbooks;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** TOOL 1 SERVICE – searches the textbook catalogue by title words or ISBN. */
public class BookSearchService {
    static final String QUILLMARK = "generated";
    private final TextbookService textbooks;

    public BookSearchService(TextbookService textbooks) {
        this.textbooks = textbooks;
    }

    public String searchBooks(String keyword) {
        // 1. Blank input: don't return the whole catalogue
        if (keyword == null || keyword.isBlank()) {
            return "Please give a title keyword or ISBN to search for.";
        }

        // 2. Two cleaned-up versions of the same input
        String isbnQuery = keyword.replaceAll("[-\\s]", ""); // "978-0-00-000010-1" -> "9780000000101"
        String[] words = keyword.trim().toLowerCase(Locale.ROOT).split("\\s+"); // "Java Data" -> ["java", "data"]

        // 3. A book matches if EITHER its ISBN or its title matches <-- ISBN vs title
        // happens here
        List<Book> hits = textbooks.books().stream()
                .filter(b -> b.isbn().contains(isbnQuery) || titleHasAllWords(b, words))
                .toList();

        if (hits.isEmpty()) {
            return "No books match '" + keyword + "'.";
        }
        return hits.stream()
                .map(this::formatLine)
                .collect(Collectors.joining("\n"));
    }

    /** True if the title contains every word, in any order. */
    private boolean titleHasAllWords(Book b, String[] words) {
        String title = b.title().toLowerCase(Locale.ROOT);
        for (String w : words) {
            if (!title.contains(w)) {
                return false; // one missing word = no match
            }
        }
        return true;
    }

    /** One result line; the ternary rewritten as a normal if. */
    private String formatLine(Book b) {
        String line = formatIsbn(b.isbn()) + " " + b.title() + " (ed. " + b.edition() + ", " + b.year() + ")";
        if (b.superseded()) {
            line += " [superseded]";
        }
        return line;
    }

    /**
     * Displays a 13-digit ISBN with hyphens (3-1-2-6-1, e.g. 978-0-00-000010-1) for
     * readability.
     * This also stops the privacy guardrail mistaking a bare 13-digit number for a
     * phone number.
     * Anything that isn't exactly 13 digits is returned unchanged.
     */
    static String formatIsbn(String isbn) {
        if (isbn == null || !isbn.matches("\\d{13}")) {
            return isbn;
        }
        return isbn.substring(0, 3) + "-" + isbn.substring(3, 4) + "-" + isbn.substring(4, 6)
                + "-" + isbn.substring(6, 12) + "-" + isbn.substring(12);
    }
}