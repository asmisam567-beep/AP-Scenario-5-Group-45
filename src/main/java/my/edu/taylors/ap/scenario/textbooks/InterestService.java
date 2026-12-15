package my.edu.taylors.ap.scenario.textbooks;

import my.edu.taylors.ap.data.JsonStore;
import my.edu.taylors.ap.data.DataAccessException;
import my.edu.taylors.ap.scenario.textbooks.TextbookExceptions.UnknownListingException;

// AI-assisted draft: review and declare before submission.
public class InterestService {
    private final JsonStore<Listing> listings;
    private final JsonStore<Interest> interests;
    public InterestService(JsonStore<Listing> listings, JsonStore<Interest> interests) {
        this.listings = listings;
        this.interests = interests;
    }
    public synchronized String expressInterest(String buyerId, String listingId)
            throws DataAccessException, UnknownListingException {
        if (buyerId == null || buyerId.isBlank()) return "Invalid buyer ID.";
        if (listingId == null || listingId.isBlank()) throw new UnknownListingException("missing");
        String id = listingId.trim();
        Listing listing = listings.findAll().stream()
                .filter(l -> l.listingId().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new UnknownListingException(id));
        if (buyerId.equals(listing.sellerId())) return "You cannot express interest in your own listing.";
        Interest interest = new Interest(listing.listingId(), buyerId);
        if (interests.findAll().contains(interest)) return "Your interest has already been recorded.";
        interests.append(interest);
        return "Interest recorded successfully for listing " + listing.listingId()
                + ". Please arrange meet-ups through the platform.";
    }
}
