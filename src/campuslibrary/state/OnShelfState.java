package campuslibrary.state;

import campuslibrary.mvc.model.HoldRequest;
//Concrete State
public class OnShelfState implements ResourceState {
    private final LibraryResource resource;

    public OnShelfState(LibraryResource resource) {
        this.resource = resource;
    }

    @Override
    public void checkout(String patronId) {
        resource.assignBorrower(patronId);
        resource.setState(new CheckedOutState(resource));
    }

    @Override
    public void returnResource() {
        throw new IllegalStateException(
                "Cannot return " + resource.getResourceCode() + ": resource is already ON_SHELF.");
    }

    @Override
    public void placeHold(HoldRequest request) {
        throw new IllegalStateException(
                "Cannot place hold on " + resource.getResourceCode()
                        + ": resource is ON_SHELF and available for direct checkout.");
    }

    @Override
    public void cancelHold(String patronId) {
        throw new IllegalStateException(
                "Cannot cancel hold on " + resource.getResourceCode()
                        + ": resource has no active hold.");
    }

    @Override
    public String getStatusName() {
        return "ON_SHELF";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
