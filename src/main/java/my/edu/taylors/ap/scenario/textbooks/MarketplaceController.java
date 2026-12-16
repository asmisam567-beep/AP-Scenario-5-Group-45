// AI-ASSISTED: Claude (Anthropic), 2026-12-16
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import my.edu.taylors.ap.scenario.common.Money;

public class MarketplaceController {
    private final MarketplaceService service;

    public MarketplaceController(MarketplaceService service) {
        this.service = service;
    }

    @Tool("List the current user's own textbook listings. You MUST call this straight away when the user asks e.g. 'show my listings' or 'what books am I selling?'. Returns listing ID, title, ISBN, condition and asking price.")
    public String listMyListings(@ToolMemoryId String userId) throws Exception {
        return service.listOwnListings(userId);
    }

    @Tool("Edit one of the current user's textbook listings. Requires listing ID, condition grade, asking price in RM, and defects.")
    public String editListing(
            @ToolMemoryId String userId,
            @P("Listing ID") String listingId,
            @P("New condition grade A, B, C or D") String condition,
            @P("New asking price in RM") String priceRm,
            @P("Defects description, empty if none") String defects
    ) throws Exception {
        return service.updateListing(userId, listingId, condition, priceRm, defects);
    }

    @Tool("Remove one of the current user's textbook listings.")
    public String removeListing(
            @ToolMemoryId String userId,
            @P("Listing ID") String listingId
    ) throws Exception {
        return service.removeListing(userId, listingId);
    }

    @Tool("Buy a textbook: create a purchase request for an available listing. You MUST call this when the user says e.g. 'Buy listing TX-0001'. Returns the purchase ID and total including platform fee.")
    public String purchaseBook(
            @ToolMemoryId String userId,
            @P("Listing ID") String listingId
    ) throws Exception {
        Purchase purchase = service.createPurchase(userId, listingId);
        return "Purchase request " + purchase.purchaseId()
                + " created. Status: " + purchase.status()
                + ". Total including platform fee: "
                + Money.rm(purchase.totalSen())
                + ". Arrange the exchange through the platform.";
    }

    @Tool("Cancel a pending purchase request created by the current buyer.")
    public String cancelPurchase(
            @ToolMemoryId String userId,
            @P("Purchase ID") String purchaseId
    ) throws Exception {
        return service.cancelPurchase(userId, purchaseId);
    }

    @Tool("Mark a pending purchase as completed. Only the buyer or seller involved can do this.")
    public String completePurchase(
            @ToolMemoryId String userId,
            @P("Purchase ID") String purchaseId
    ) throws Exception {
        return service.completePurchase(userId, purchaseId);
    }
}
