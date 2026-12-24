package campuslibrary.state;

import campuslibrary.mvc.model.HoldRequest;

public interface ResourceState {
    void checkout(String patronId);
    void returnResource();
    void placeHold(HoldRequest request);
    void cancelHold(String patronId);
    String getStatusName();
    boolean isAvailable(); //true only on the shelf
}
