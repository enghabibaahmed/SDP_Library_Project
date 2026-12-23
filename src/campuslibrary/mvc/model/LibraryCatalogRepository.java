package campuslibrary.mvc.model;

import campuslibrary.iterator.AuthorFilterIterator;
import campuslibrary.iterator.AvailableResourceIterator;
import campuslibrary.iterator.CategoryFilterIterator;
import campuslibrary.iterator.ResourceIterator;
import campuslibrary.state.LibraryResource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LibraryCatalogRepository {
    private final List<LibraryResource> resources;
    private final List<Patron> patrons;
    private final List<CheckoutRecord> checkoutRecords;
    private final List<HoldRequest> holdRequests;
    private int loanSequence;
    private int holdSequence;

    public LibraryCatalogRepository() {
        this.resources = new ArrayList<>();
        this.patrons = new ArrayList<>();
        this.checkoutRecords = new ArrayList<>();
        this.holdRequests = new ArrayList<>();
        this.loanSequence = 1000;
        this.holdSequence = 5000;
    }

    public void addResource(LibraryResource resource) {
        if (resource == null) {
            throw new IllegalArgumentException("Resource must not be null.");
        }
        if (findResourceByCode(resource.getResourceCode()) != null) {
            throw new IllegalArgumentException(
                    "Duplicate resource code: " + resource.getResourceCode() + ".");
        }
        resources.add(resource);
    }

    public LibraryResource findResourceByCode(String resourceCode) {
        if (resourceCode == null) {
            return null;
        }
        for (LibraryResource current : resources) {
            if (current.getResourceCode().equalsIgnoreCase(resourceCode.trim())) {
                return current;
            }
        }
        return null;
    }

    public List<LibraryResource> getAllResources() {
        return Collections.unmodifiableList(resources);
    }

    public List<LibraryResource> searchResources(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllResources();
        }
        String query = keyword.trim().toLowerCase();
        List<LibraryResource> matches = new ArrayList<>();
        for (LibraryResource item : resources) {
            if (item.getResourceCode().toLowerCase().contains(query)
                    || item.getTitle().toLowerCase().contains(query)
                    || item.getAuthor().toLowerCase().contains(query)
                    || item.getCategory().name().toLowerCase().contains(query)) {
                matches.add(item);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public void registerPatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron must not be null.");
        }
        if (findPatronById(patron.getPatronId()) != null) {
            throw new IllegalArgumentException(
                    "Duplicate patron ID: " + patron.getPatronId() + ".");
        }
        patrons.add(patron);
    }

    public Patron findPatronById(String patronId) {
        if (patronId == null) {
            return null;
        }
        for (Patron current : patrons) {
            if (current.getPatronId().equalsIgnoreCase(patronId.trim())) {
                return current;
            }
        }
        return null;
    }

    public List<Patron> getAllPatrons() {
        return Collections.unmodifiableList(patrons);
    }

    public String nextLoanId() {
        loanSequence++;
        return "LN-" + loanSequence;
    }

    public String peekNextHoldId() {
        return "HD-" + (holdSequence + 1);
    }

    public void recordCheckout(CheckoutRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("CheckoutRecord must not be null.");
        }
        checkoutRecords.add(record);
    }

    public CheckoutRecord findActiveCheckoutForResource(String resourceCode) {
        if (resourceCode == null) {
            return null;
        }
        for (CheckoutRecord record : checkoutRecords) {
            if (record.isActive() && record.getResourceCode().equalsIgnoreCase(resourceCode.trim())) {
                return record;
            }
        }
        return null;
    }

    public List<CheckoutRecord> getActiveCheckoutsByPatron(String patronId) {
        List<CheckoutRecord> active = new ArrayList<>();
        for (CheckoutRecord record : checkoutRecords) {
            if (record.isActive() && record.getPatronId().equalsIgnoreCase(patronId)) {
                active.add(record);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public List<CheckoutRecord> getAllActiveCheckouts() {
        List<CheckoutRecord> active = new ArrayList<>();
        for (CheckoutRecord record : checkoutRecords) {
            if (record.isActive()) {
                active.add(record);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public List<CheckoutRecord> getAllCheckoutRecords() {
        return Collections.unmodifiableList(checkoutRecords);
    }

    public void recordHold(HoldRequest holdRequest) {
        if (holdRequest == null) {
            throw new IllegalArgumentException("HoldRequest must not be null.");
        }
        holdSequence++;
        holdRequests.add(holdRequest);
    }

    public void deactivateHold(String patronId, String resourceCode) {
        for (HoldRequest request : holdRequests) {
            if (request.isActive()
                    && request.getPatronId().equalsIgnoreCase(patronId)
                    && request.getResourceCode().equalsIgnoreCase(resourceCode)) {
                request.deactivate();
                return;
            }
        }
    }

    public List<HoldRequest> getActiveHolds() {
        List<HoldRequest> active = new ArrayList<>();
        for (HoldRequest request : holdRequests) {
            if (request.isActive()) {
                active.add(request);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public ResourceIterator createAvailableIterator() {
        return new AvailableResourceIterator(resources);
    }

    public ResourceIterator createCategoryIterator(ResourceCategory category) {
        return new CategoryFilterIterator(resources, category);
    }

    public ResourceIterator createAuthorIterator(String authorKeyword) {
        return new AuthorFilterIterator(resources, authorKeyword);
    }
}
