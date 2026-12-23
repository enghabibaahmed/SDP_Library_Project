package campuslibrary.mvc.controller;

import campuslibrary.mvc.model.CheckoutRecord;
import campuslibrary.mvc.model.HoldRequest;
import campuslibrary.mvc.model.LibraryModel;
import campuslibrary.mvc.model.Patron;
import campuslibrary.mvc.model.ResourceCategory;
import campuslibrary.mvc.view.LibraryView;
import campuslibrary.state.LibraryResource;

import java.time.LocalDate;
import java.util.List;

public class CampusLibraryController {
    private final LibraryModel model;
    private final LibraryView view;

    public CampusLibraryController(LibraryModel model, LibraryView view) {
        this.model = model;
        this.view = view;
    }

    public void showBanner(String title, String subtitle) {
        view.renderBanner(title, subtitle);
    }

    public void startSection(String title) {
        view.renderSectionHeader(title);
    }

    public void handleRegisterPatron(Patron patron) {
        try {
            model.registerPatron(patron);
            view.renderSuccess("Registered patron: " + patron);
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Register Patron", ex.getMessage());
        }
    }

    public void handleAddResource(LibraryResource resource) {
        try {
            model.addResource(resource);
            view.renderSuccess("Added resource: " + resource.getResourceCode() + " - " + resource.getTitle());
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Add Resource", ex.getMessage());
        }
    }

    public void handleCheckout(String patronId, String resourceCode, LocalDate checkoutDate) {
        try {
            CheckoutRecord record = model.checkoutResource(patronId, resourceCode, checkoutDate);
            view.renderCheckoutReceipt(record);
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Checkout (" + patronId + " -> " + resourceCode + ")", ex.getMessage());
        }
    }

    public void handleReturn(String resourceCode, LocalDate returnDate) {
        try {
            CheckoutRecord closedLoan = model.returnResource(resourceCode, returnDate);
            String loanId = closedLoan != null ? closedLoan.getRecordId() : "N/A";
            view.renderSuccess("Returned resource " + resourceCode + " (closed loan " + loanId + ")");
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Return (" + resourceCode + ")", ex.getMessage());
        }
    }

    public void handlePlaceHold(String patronId, String resourceCode, LocalDate requestDate) {
        try {
            HoldRequest request = model.placeHold(patronId, resourceCode, requestDate);
            view.renderSuccess("Hold placed: " + request.getHoldId()
                    + " for patron " + patronId + " on " + resourceCode);
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Place Hold (" + patronId + " -> " + resourceCode + ")", ex.getMessage());
        }
    }

    public void handleCancelHold(String patronId, String resourceCode) {
        try {
            model.cancelHold(patronId, resourceCode);
            view.renderSuccess("Hold cancelled for patron " + patronId + " on " + resourceCode);
            flushAlerts();
        } catch (RuntimeException ex) {
            view.renderError("Cancel Hold (" + patronId + " -> " + resourceCode + ")", ex.getMessage());
        }
    }

    public void showAllPatrons() {
        view.renderPatrons(model.listPatrons());
    }

    public void showFullCatalog() {
        view.renderCatalog("Full Library Catalog", model.listAllResources());
    }

    public void showAvailableCatalog() {
        view.renderCatalog("Available Resources [AvailableResourceIterator]",
                model.listAvailableResources());
    }

    public void showCatalogByCategory(ResourceCategory category) {
        view.renderCatalog("Filtered by Category=" + category + " [CategoryFilterIterator]",
                model.listResourcesByCategory(category));
    }

    public void showCatalogByAuthor(String authorKeyword) {
        view.renderCatalog("Filtered by Author='" + authorKeyword + "' [AuthorFilterIterator]",
                model.listResourcesByAuthor(authorKeyword));
    }

    public void showSearchResults(String keyword) {
        view.renderCatalog("Catalog Search for '" + keyword + "'",
                model.searchCatalog(keyword));
    }

    public void showActiveLoans() {
        view.renderActiveLoans(model.listActiveLoans());
    }

    public void showActiveHolds() {
        view.renderActiveHolds(model.listActiveHolds());
    }

    public void showActivityLogSummary() {
        view.renderActivityLog(model.getActivityLog());
        view.renderInfo("Total patron alerts delivered across session: "
                + model.getTotalAlertCount());
    }

    private void flushAlerts() {
        List<String> newlyGenerated = model.getNewAlerts();
        if (!newlyGenerated.isEmpty()) {
            view.renderAlerts(newlyGenerated);
        }
    }
}
