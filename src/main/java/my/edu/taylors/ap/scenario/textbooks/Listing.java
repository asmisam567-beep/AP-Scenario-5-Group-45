package my.edu.taylors.ap.scenario.textbooks;

public record Listing(String listingId, String isbn, String sellerId, String sellerEmail, String sellerPhone,
                      String condition, long askingSen, String defects) { }
