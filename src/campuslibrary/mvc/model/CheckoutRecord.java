package campuslibrary.mvc.model;

import java.time.LocalDate;

public class CheckoutRecord {
    private final String recordId;
    private final String patronId;
    private final String resourceCode;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private final String appliedPolicyName;

    public CheckoutRecord(
            String recordId,
            String patronId,
            String resourceCode,
            LocalDate checkoutDate,
            LocalDate dueDate,
            String appliedPolicyName) {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new IllegalArgumentException("Record ID must not be empty.");
        }
        if (patronId == null || patronId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron ID must not be empty.");
        }
        if (resourceCode == null || resourceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource code must not be empty.");
        }
        if (checkoutDate == null || dueDate == null) {
            throw new IllegalArgumentException("Checkout and due dates must not be null.");
        }
        this.recordId = recordId.trim();
        this.patronId = patronId.trim();
        this.resourceCode = resourceCode.trim();
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.appliedPolicyName = appliedPolicyName;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getAppliedPolicyName() {
        return appliedPolicyName;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public void markReturned(LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date must not be null.");
        }
        if (!isActive()) {
            throw new IllegalStateException("Checkout record " + recordId + " is already closed.");
        }
        this.returnDate = returnDate;
    }
}
