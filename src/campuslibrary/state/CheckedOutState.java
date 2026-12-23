package campuslibrary.state;

import campuslibrary.mvc.model.HoldRequest;

public class CheckedOutState implements ResourceState {
    private final LibraryResource resource;

    public CheckedOutState(LibraryResource resource) {
        this.resource = resource;
    }

    @Override
    public void checkout(String patronId) {
        throw new IllegalStateException(
                "Cannot check out " + resource.getResourceCode()
                        + ": currently CHECKED_OUT by patron " + resource.getCurrentBorrowerId() + ".");
    }

    @Override
    public void returnResource() {
        resource.clearBorrower();
        if (resource.hasQueuedHolds()) {
            HoldRequest nextHold = resource.pollNextHold();
            resource.assignHoldShelfPatron(nextHold.getPatronId());
            resource.setState(new OnHoldState(resource));
        } else {
            resource.setState(new OnShelfState(resource));
        }
    }

    @Override
    public void placeHold(HoldRequest request) {
        resource.enqueueHold(request);
    }

    @Override
    public void cancelHold(String patronId) {
        boolean removed = resource.removeHoldForPatron(patronId);
        if (!removed) {
            throw new IllegalStateException(
                    "Patron " + patronId + " does not have a queued hold on " + resource.getResourceCode() + ".");
        }
    }

    @Override
    public String getStatusName() {
        return "CHECKED_OUT";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }
}
