package campuslibrary.state;

import campuslibrary.mvc.model.HoldRequest;
import campuslibrary.mvc.model.ResourceCategory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class LibraryResource {
    private final String resourceCode;
    private final String title;
    private final String author;
    private final ResourceCategory category;
    private ResourceState currentState;
    private final Deque<HoldRequest> holdQueue;
    private String currentBorrowerId;
    private String reservedForPatronId;

    public LibraryResource(String resourceCode, String title, String author, ResourceCategory category) {
        if (resourceCode == null || resourceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource code must not be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource title must not be empty.");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource author must not be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Resource category must not be null.");
        }
        this.resourceCode = resourceCode.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.category = category;
        this.holdQueue = new ArrayDeque<>();
        this.currentState = new OnShelfState(this);
    }

    public void checkout(String patronId) {
        if (patronId == null || patronId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron ID must not be empty.");
        }
        currentState.checkout(patronId.trim());
    }

    public void returnResource() {
        currentState.returnResource();
    }

    public void placeHold(HoldRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Hold request must not be null.");
        }
        currentState.placeHold(request);
    }

    public void cancelHold(String patronId) {
        if (patronId == null || patronId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron ID must not be empty.");
        }
        currentState.cancelHold(patronId.trim());
    }

    void setState(ResourceState nextState) {
        if (nextState == null) {
            throw new IllegalArgumentException("Next resource state must not be null.");
        }
        this.currentState = nextState;
    }

    void assignBorrower(String patronId) {
        this.currentBorrowerId = patronId;
    }

    void clearBorrower() {
        this.currentBorrowerId = null;
    }

    void assignHoldShelfPatron(String patronId) {
        this.reservedForPatronId = patronId;
    }

    void clearHoldShelfPatron() {
        this.reservedForPatronId = null;
    }

    void enqueueHold(HoldRequest request) {
        String patronId = request.getPatronId();
        if (patronId.equals(currentBorrowerId)) {
            throw new IllegalStateException(
                    "Patron " + patronId + " currently holds the active loan for " + resourceCode + ".");
        }
        if (patronId.equals(reservedForPatronId)) {
            throw new IllegalStateException(
                    "Patron " + patronId + " already has " + resourceCode + " reserved on the hold shelf.");
        }
        for (HoldRequest existing : holdQueue) {
            if (existing.getPatronId().equals(patronId)) {
                throw new IllegalStateException(
                        "Patron " + patronId + " already has a queued hold on " + resourceCode + ".");
            }
        }
        holdQueue.addLast(request);
    }

    boolean removeHoldForPatron(String patronId) {
        List<HoldRequest> remaining = new ArrayList<>();
        boolean removed = false;
        while (!holdQueue.isEmpty()) {
            HoldRequest head = holdQueue.removeFirst();
            if (!removed && head.getPatronId().equals(patronId)) {
                head.deactivate();
                removed = true;
            } else {
                remaining.add(head);
            }
        }
        for (HoldRequest kept : remaining) {
            holdQueue.addLast(kept);
        }
        return removed;
    }

    HoldRequest pollNextHold() {
        return holdQueue.pollFirst();
    }

    boolean hasQueuedHolds() {
        return !holdQueue.isEmpty();
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public ResourceCategory getCategory() {
        return category;
    }

    public String getStatusLabel() {
        return currentState.getStatusName();
    }

    public boolean isAvailable() {
        return currentState.isAvailable();
    }

    public String getCurrentBorrowerId() {
        return currentBorrowerId;
    }

    public String getReservedForPatronId() {
        return reservedForPatronId;
    }

    public List<HoldRequest> getHoldQueueSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(holdQueue));
    }
}
