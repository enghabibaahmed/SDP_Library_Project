package campuslibrary.mvc.model;

import campuslibrary.facade.CirculationDesk;
import campuslibrary.observer.ActivityHistoryLogger;
import campuslibrary.observer.PatronAlertService;
import campuslibrary.state.LibraryResource;

import java.time.LocalDate;
import java.util.List;

// MVC Model: the application-facing entry point used by the Controller.
// As in Lab 06, it keeps one Facade reference and simply delegates to it.
// It also gives the Controller read access to what the two observers collected.
public class LibraryModel {
    private final CirculationDesk circulationDesk;
    private final ActivityHistoryLogger historyLogger;
    private final PatronAlertService alertService;

    public LibraryModel(
            CirculationDesk circulationDesk,
            ActivityHistoryLogger historyLogger,
            PatronAlertService alertService) {
        this.circulationDesk = circulationDesk;
        this.historyLogger = historyLogger;
        this.alertService = alertService;
    }

    public void registerPatron(Patron patron) {
        circulationDesk.registerPatron(patron);
    }

    public void addResource(LibraryResource resource) {
        circulationDesk.addResource(resource);
    }

    public CheckoutRecord checkoutResource(String patronId, String resourceCode, LocalDate checkoutDate) {
        return circulationDesk.checkoutResource(patronId, resourceCode, checkoutDate);
    }

    public CheckoutRecord returnResource(String resourceCode, LocalDate returnDate) {
        return circulationDesk.returnResource(resourceCode, returnDate);
    }

    public HoldRequest placeHold(String patronId, String resourceCode, LocalDate requestDate) {
        return circulationDesk.placeHold(patronId, resourceCode, requestDate);
    }

    public void cancelHold(String patronId, String resourceCode) {
        circulationDesk.cancelHold(patronId, resourceCode);
    }

    public List<Patron> listPatrons() {
        return circulationDesk.listPatrons();
    }

    public List<LibraryResource> listAllResources() {
        return circulationDesk.listAllResources();
    }

    public List<LibraryResource> listAvailableResources() {
        return circulationDesk.listAvailableResources();
    }

    public List<LibraryResource> listResourcesByCategory(ResourceCategory category) {
        return circulationDesk.listResourcesByCategory(category);
    }

    public List<LibraryResource> listResourcesByAuthor(String authorKeyword) {
        return circulationDesk.listResourcesByAuthor(authorKeyword);
    }

    public List<LibraryResource> searchCatalog(String keyword) {
        return circulationDesk.searchCatalog(keyword);
    }

    public List<CheckoutRecord> listActiveLoans() {
        return circulationDesk.listActiveLoans();
    }

    public List<HoldRequest> listActiveHolds() {
        return circulationDesk.listActiveHolds();
    }

    public List<String> getNewAlerts() {
        return alertService.drainPendingAlerts();
    }

    public List<String> getActivityLog() {
        return historyLogger.getEntries();
    }

    public int getTotalAlertCount() {
        return alertService.getAllAlerts().size();
    }
}
