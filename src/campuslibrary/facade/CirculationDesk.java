package campuslibrary.facade;

import campuslibrary.iterator.ResourceIterator;
import campuslibrary.mvc.model.CheckoutRecord;
import campuslibrary.mvc.model.HoldRequest;
import campuslibrary.mvc.model.LibraryCatalogRepository;
import campuslibrary.mvc.model.Patron;
import campuslibrary.mvc.model.PatronRole;
import campuslibrary.mvc.model.ResourceCategory;
import campuslibrary.observer.CatalogEventPublisher;
import campuslibrary.state.LibraryResource;
import campuslibrary.strategy.FacultyLoanRule;
import campuslibrary.strategy.LoanPolicyEngine;
import campuslibrary.strategy.LoanRuleStrategy;
import campuslibrary.strategy.StudentLoanRule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CirculationDesk {
    private final LibraryCatalogRepository repository;
    private final LoanPolicyEngine policyEngine;
    private final CatalogEventPublisher eventPublisher;

    public CirculationDesk(
            LibraryCatalogRepository repository,
            LoanPolicyEngine policyEngine,
            CatalogEventPublisher eventPublisher) {
        if (repository == null || policyEngine == null || eventPublisher == null) {
            throw new IllegalArgumentException("CirculationDesk subsystems must not be null.");
        }
        this.repository = repository;
        this.policyEngine = policyEngine;
        this.eventPublisher = eventPublisher;
    }

    public void registerPatron(Patron patron) {
        repository.registerPatron(patron);
        eventPublisher.publishEvent(
                "PATRON_REGISTERED",
                null,
                patron.getPatronId(),
                "Registered " + patron.getFullName() + " as " + patron.getRole());
    }

    public void addResource(LibraryResource resource) {
        repository.addResource(resource);
        eventPublisher.publishEvent(
                "RESOURCE_ADDED",
                resource.getResourceCode(),
                null,
                "Added '" + resource.getTitle() + "' [" + resource.getCategory() + "]");
    }

    public CheckoutRecord checkoutResource(String patronId, String resourceCode, LocalDate checkoutDate) {
        Patron patron = requirePatron(patronId);
        LibraryResource resource = requireResource(resourceCode);

        policyEngine.setLoanRuleStrategy(createLoanRuleFor(patron.getRole()));
        int activeLoans = repository.getActiveCheckoutsByPatron(patron.getPatronId()).size();
        policyEngine.validateLoanEligibility(patron, activeLoans);
        LocalDate dueDate = policyEngine.calculateDueDate(checkoutDate);
        String policyName = policyEngine.getAppliedPolicyName();

        boolean fulfillingHoldShelf = "ON_HOLD".equals(resource.getStatusLabel())
                && patron.getPatronId().equals(resource.getReservedForPatronId());

        resource.checkout(patron.getPatronId());

        if (fulfillingHoldShelf) {
            repository.deactivateHold(patron.getPatronId(), resource.getResourceCode());
        }

        CheckoutRecord record = new CheckoutRecord(
                repository.nextLoanId(),
                patron.getPatronId(),
                resource.getResourceCode(),
                checkoutDate,
                dueDate,
                policyName);
        repository.recordCheckout(record);

        eventPublisher.publishEvent(
                "CHECKOUT",
                resource.getResourceCode(),
                patron.getPatronId(),
                "Checked out '" + resource.getTitle() + "' due " + dueDate + " under " + policyName);
        return record;
    }

    public CheckoutRecord returnResource(String resourceCode, LocalDate returnDate) {
        LibraryResource resource = requireResource(resourceCode);
        CheckoutRecord activeLoan = repository.findActiveCheckoutForResource(resource.getResourceCode());

        resource.returnResource();

        String returningPatronId = activeLoan != null ? activeLoan.getPatronId() : null;
        if (activeLoan != null) {
            activeLoan.markReturned(returnDate);
        }

        eventPublisher.publishEvent(
                "RETURN",
                resource.getResourceCode(),
                returningPatronId,
                "Returned '" + resource.getTitle() + "'; status is now " + resource.getStatusLabel());

        if ("ON_HOLD".equals(resource.getStatusLabel()) && resource.getReservedForPatronId() != null) {
            eventPublisher.publishEvent(
                    "HOLD_READY",
                    resource.getResourceCode(),
                    resource.getReservedForPatronId(),
                    "'" + resource.getTitle() + "' moved to hold shelf for pickup");
        }
        return activeLoan;
    }

    public HoldRequest placeHold(String patronId, String resourceCode, LocalDate requestDate) {
        Patron patron = requirePatron(patronId);
        LibraryResource resource = requireResource(resourceCode);

        HoldRequest request = new HoldRequest(
                repository.peekNextHoldId(),
                patron.getPatronId(),
                resource.getResourceCode(),
                requestDate);
        resource.placeHold(request);
        repository.recordHold(request);

        eventPublisher.publishEvent(
                "HOLD_PLACED",
                resource.getResourceCode(),
                patron.getPatronId(),
                "Placed hold " + request.getHoldId() + " on '" + resource.getTitle() + "'");
        return request;
    }

    public void cancelHold(String patronId, String resourceCode) {
        Patron patron = requirePatron(patronId);
        LibraryResource resource = requireResource(resourceCode);
        String previousHoldShelfPatron = resource.getReservedForPatronId();

        resource.cancelHold(patron.getPatronId());
        repository.deactivateHold(patron.getPatronId(), resource.getResourceCode());

        eventPublisher.publishEvent(
                "HOLD_CANCELLED",
                resource.getResourceCode(),
                patron.getPatronId(),
                "Cancelled hold on '" + resource.getTitle() + "'; status is now " + resource.getStatusLabel());

        String nextHoldShelfPatron = resource.getReservedForPatronId();
        if (nextHoldShelfPatron != null && !nextHoldShelfPatron.equals(previousHoldShelfPatron)) {
            eventPublisher.publishEvent(
                    "HOLD_READY",
                    resource.getResourceCode(),
                    nextHoldShelfPatron,
                    "Promoted to hold shelf for '" + resource.getTitle() + "'");
        }
    }

    public List<LibraryResource> listAllResources() {
        return repository.getAllResources();
    }

    public List<LibraryResource> listAvailableResources() {
        return collectFromIterator(repository.createAvailableIterator());
    }

    public List<LibraryResource> listResourcesByCategory(ResourceCategory category) {
        return collectFromIterator(repository.createCategoryIterator(category));
    }

    public List<LibraryResource> listResourcesByAuthor(String authorKeyword) {
        return collectFromIterator(repository.createAuthorIterator(authorKeyword));
    }

    public List<LibraryResource> searchCatalog(String keyword) {
        return repository.searchResources(keyword);
    }

    public List<CheckoutRecord> listActiveLoans() {
        return repository.getAllActiveCheckouts();
    }

    public List<HoldRequest> listActiveHolds() {
        return repository.getActiveHolds();
    }

    public List<Patron> listPatrons() {
        return repository.getAllPatrons();
    }

    // Chooses the borrowing strategy from the patron's membership category
    // (selection by switch on an enum, as in the Lab 05 factory).
    private LoanRuleStrategy createLoanRuleFor(PatronRole role) {
        switch (role) {
            case FACULTY:
                return new FacultyLoanRule();
            case STUDENT:
                return new StudentLoanRule();
            default:
                throw new IllegalArgumentException("Unsupported patron role: " + role);
        }
    }

    private List<LibraryResource> collectFromIterator(ResourceIterator iterator) {
        List<LibraryResource> results = new ArrayList<>();
        while (iterator.hasNext()) {
            results.add(iterator.next());
        }
        return Collections.unmodifiableList(results);
    }

    private Patron requirePatron(String patronId) {
        Patron patron = repository.findPatronById(patronId);
        if (patron == null) {
            throw new IllegalArgumentException("Unknown patron ID: " + patronId);
        }
        return patron;
    }

    private LibraryResource requireResource(String resourceCode) {
        LibraryResource resource = repository.findResourceByCode(resourceCode);
        if (resource == null) {
            throw new IllegalArgumentException("Unknown resource code: " + resourceCode);
        }
        return resource;
    }
}
