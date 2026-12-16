// AI-ASSISTED: Claude (Anthropic), 2026-12-16
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.model.output.structured.Description;

/** STRUCTURED OUTPUT target for "selling my Liang Java book, 11th ed, some highlighting, RM45". */
@Description("a request to list a used textbook for sale")
public record ListingRequest(
        @Description("ISBN-13 of the book, digits only, chosen from the catalogue") String isbn,
        @Description("condition grade: A = like new, B = good, C = fair, D = poor") String condition,
        @Description("asking price in ringgit as a decimal string with two decimals; empty string if the seller did not state a price") String askingPriceRm,
        @Description("description of defects such as missing pages or heavy notes; empty if none") String defects) { }
