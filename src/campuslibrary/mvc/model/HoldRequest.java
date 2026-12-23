package campuslibrary.mvc.model;

import java.time.LocalDate;

public class HoldRequest {
    private final String holdId;
    private final String patronId;
    private final String resourceCode;
    private final LocalDate requestedDate;
    private boolean active;

    public HoldRequest(String holdId, String patronId, String resourceCode, LocalDate requestedDate) {
        if (holdId == null || holdId.trim().isEmpty()) {
            throw new IllegalArgumentException("Hold ID must not be empty.");
        }
        if (patronId == null || patronId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron ID must not be empty.");
        }
        if (resourceCode == null || resourceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource code must not be empty.");
        }
        if (requestedDate == null) {
            throw new IllegalArgumentException("Requested date must not be null.");
        }
        this.holdId = holdId.trim();
        this.patronId = patronId.trim();
        this.resourceCode = resourceCode.trim();
        this.requestedDate = requestedDate;
        this.active = true;
    }

    public String getHoldId() {
        return holdId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public LocalDate getRequestedDate() {
        return requestedDate;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }
}
