package campuslibrary;

import campuslibrary.facade.CirculationDesk;
import campuslibrary.mvc.controller.CampusLibraryController;
import campuslibrary.mvc.model.LibraryCatalogRepository;
import campuslibrary.mvc.model.LibraryModel;
import campuslibrary.mvc.model.Patron;
import campuslibrary.mvc.model.PatronRole;
import campuslibrary.mvc.model.ResourceCategory;
import campuslibrary.mvc.view.LibraryView;
import campuslibrary.observer.ActivityHistoryLogger;
import campuslibrary.observer.CatalogEventPublisher;
import campuslibrary.observer.PatronAlertService;
import campuslibrary.state.LibraryResource;
import campuslibrary.strategy.FacultyLoanRule;
import campuslibrary.strategy.LoanPolicyEngine;
import campuslibrary.strategy.StudentLoanRule;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        // 1. Assemble subsystems (Model, Strategy Context, Observer Subject, Concrete Observers, Facade, View, Controller)
        LibraryCatalogRepository repository = new LibraryCatalogRepository();
        LoanPolicyEngine policyEngine = new LoanPolicyEngine();
        CatalogEventPublisher eventPublisher = new CatalogEventPublisher();

        ActivityHistoryLogger historyLogger = new ActivityHistoryLogger(eventPublisher);
        PatronAlertService alertService = new PatronAlertService(eventPublisher);

        CirculationDesk circulationDesk = new CirculationDesk(repository, policyEngine, eventPublisher);
        LibraryModel model = new LibraryModel(circulationDesk, historyLogger, alertService);
        LibraryView view = new LibraryView();
        CampusLibraryController controller = new CampusLibraryController(model, view);

        LocalDate today = LocalDate.of(2026, 12, 16);

        controller.showBanner(
                "SMART CAMPUS SERVICES - SCENARIO A: LIBRARY SERVICES",
                "CSE336s Software Design Patterns (Fall 2026) | 6 Patterns: MVC, Strategy, Observer, State, Iterator, Facade");

        // STEP 1: Seed sample patrons & multi-category catalog resources
        controller.startSection("STEP 1: Register Patrons & Populate Catalog (MVC + Facade + Observer)");
        controller.handleRegisterPatron(new Patron("PT-101", "Nadia Hassan", PatronRole.STUDENT));
        controller.handleRegisterPatron(new Patron("PT-102", "Prof. Tarek Mansour", PatronRole.FACULTY));
        controller.handleRegisterPatron(new Patron("PT-103", "Karim Adel", PatronRole.STUDENT));

        controller.handleAddResource(new LibraryResource(
                "BK-201", "Head First Design Patterns", "Eric Freeman", ResourceCategory.BOOK));
        controller.handleAddResource(new LibraryResource(
                "BK-202", "Clean Architecture", "Robert C. Martin", ResourceCategory.BOOK));
        controller.handleAddResource(new LibraryResource(
                "JR-301", "IEEE Software Engineering Review", "IEEE Computer Society", ResourceCategory.JOURNAL));
        controller.handleAddResource(new LibraryResource(
                "MD-401", "UML Modeling Workshop DVD", "Eric Freeman", ResourceCategory.MEDIA));
        controller.handleAddResource(new LibraryResource(
                "BK-203", "Refactoring: Improving Design", "Martin Fowler", ResourceCategory.BOOK));

        controller.showAllPatrons();
        controller.showFullCatalog();

        // STEP 2: The borrowing strategy is chosen from each patron's role
        controller.startSection("STEP 2: Strategy Pattern - Two Borrowing Policies (Student vs Faculty)");
        controller.handleCheckout("PT-101", "BK-201", today);
        controller.handleCheckout("PT-101", "JR-301", today);
        // Student max active loans = 2 -> third loan must be rejected by StudentLoanRule
        controller.handleCheckout("PT-101", "BK-202", today);

        // Faculty patron -> FacultyLoanRule (30 days, max 5 loans)
        controller.handleCheckout("PT-102", "BK-202", today);
        controller.showActiveLoans();

        // STEP 3: Custom manual Iterators (Available, Category, Author)
        controller.startSection("STEP 3: Iterator Pattern - Manual Cursor-Based Filtered Catalog Iterators");
        controller.showAvailableCatalog();
        controller.showCatalogByCategory(ResourceCategory.BOOK);
        controller.showCatalogByAuthor("Freeman");

        // STEP 4: State Pattern - Invalid operations clearly rejected
        controller.startSection("STEP 4: State Pattern - Reject Invalid State Operations");
        // Borrowing already checked-out item (BK-201 is CHECKED_OUT by PT-101)
        controller.handleCheckout("PT-103", "BK-201", today);
        // Returning item that is currently ON_SHELF (MD-401)
        controller.handleReturn("MD-401", today);
        // Placing hold on item that is ON_SHELF (BK-203)
        controller.handlePlaceHold("PT-103", "BK-203", today);

        // STEP 5: Hold queue -> Return -> Automatic OnHold handoff -> Pickup & Hold Cancellation
        controller.startSection("STEP 5: State + Facade + Observer - Hold Queue, Automatic Handoff & Pickup");
        // Karim (PT-103) and Prof. Tarek (PT-102) place holds on BK-201 (checked out by Nadia)
        controller.handlePlaceHold("PT-103", "BK-201", today);
        controller.handlePlaceHold("PT-102", "BK-201", today);
        // Duplicate hold by Karim must be rejected
        controller.handlePlaceHold("PT-103", "BK-201", today);
        controller.showActiveHolds();

        // Nadia returns BK-201 -> automatically moves to ON_HOLD for Karim (FIFO) and notifies him
        controller.handleReturn("BK-201", today.plusDays(3));
        controller.showFullCatalog();

        // Wrong patron (Nadia) attempting to borrow ON_HOLD item reserved for Karim -> rejected!
        controller.handleCheckout("PT-101", "BK-201", today.plusDays(3));

        // Karim picks up BK-201 from the hold shelf -> transitions ON_HOLD -> CHECKED_OUT
        controller.handleCheckout("PT-103", "BK-201", today.plusDays(3));

        // Prof. Tarek cancels his queued hold on BK-201
        controller.handleCancelHold("PT-102", "BK-201");

        // Also demonstrate hold cancellation directly from ON_HOLD returning resource back to ON_SHELF
        controller.handlePlaceHold("PT-103", "BK-202", today.plusDays(3));
        controller.handleReturn("BK-202", today.plusDays(4));
        controller.handleCancelHold("PT-103", "BK-202");
        controller.showFullCatalog();

        // STEP 6: Observer dynamic unsubscribe, duplicate/null guard, and re-subscribe
        controller.startSection("STEP 6: Observer Pattern - Guards, Unsubscribe & Re-Subscribe");
        // Main tests subscriptions directly through the Subject interface (as in Lab 04)
        try {
            eventPublisher.registerObserver(alertService);
        } catch (IllegalArgumentException ex) {
            view.renderError("Duplicate Observer Registration", ex.getMessage());
        }
        try {
            eventPublisher.registerObserver(null);
        } catch (IllegalArgumentException ex) {
            view.renderError("Null Observer Registration", ex.getMessage());
        }

        alertService.unsubscribe();
        view.renderInfo("PatronAlertService unsubscribed.");
        // Return JR-301 while PatronAlertService is unsubscribed (ActivityHistoryLogger still logs, no alert fired)
        controller.handleReturn("JR-301", today.plusDays(5));

        alertService.subscribe();
        view.renderInfo("PatronAlertService subscribed again.");
        // Borrow MD-401 after re-subscribing -> both observers react again
        controller.handleCheckout("PT-102", "MD-401", today.plusDays(5));

        // STEP 7: Final state & complete Activity History Audit Log
        controller.startSection("STEP 7: Final System State & Activity History Audit Log");
        controller.showActiveLoans();
        controller.showActiveHolds();
        controller.showActivityLogSummary();
    }
}
