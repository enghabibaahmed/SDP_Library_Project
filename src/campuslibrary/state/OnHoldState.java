package campuslibrary.state;

import campuslibrary.mvc.model.HoldRequest;

public class OnHoldState implements ResourceState {
    private final LibraryResource resource;

    public OnHoldState(LibraryResource resource) {
        this.resource = resource;
    }

    @Override
    public void checkout(String patronId) {
        String reservedFor = resource.getReservedForPatronId();
        if (!patronId.equals(reservedFor)) {
            throw new IllegalStateException(
                    "Cannot check out " + resource.getResourceCode()
                            + ": reserved ON_HOLD for patron " + reservedFor + ".");
        }
        resource.clearHoldShelfPatron();
        resource.assignBorrower(patronId);
        resource.setState(new CheckedOutState(resource));
    }

    @Override
    public void returnResource() {
        throw new IllegalStateException(
                "Cannot return " + resource.getResourceCode()
                        + ": resource is ON_HOLD on the pickup shelf, not checked out.");
    }

    @Override
    public void placeHold(HoldRequest request) {
        resource.enqueueHold(request);
    }

    @Override
    public void cancelHold(String patronId) {
        if (patronId.equals(resource.getReservedForPatronId())) {
            resource.clearHoldShelfPatron();
            if (resource.hasQueuedHolds()) {
                HoldRequest nextHold = resource.pollNextHold();
                resource.assignHoldShelfPatron(nextHold.getPatronId());
                resource.setState(new OnHoldState(resource));
            } else {
                resource.setState(new OnShelfState(resource));
            }
            return;
        }
        boolean removed = resource.removeHoldForPatron(patronId);
        if (!removed) {
            throw new IllegalStateException(
                    "Patron " + patronId + " does not have a hold on " + resource.getResourceCode() + ".");
        }
    }

    @Override
    public String getStatusName() {
        return "ON_HOLD";
    }

    @Override
    public boolean isAvailable() {
        return false;
    }
}
