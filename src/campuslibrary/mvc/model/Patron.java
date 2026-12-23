package campuslibrary.mvc.model;

public class Patron {
    private final String patronId;
    private final String fullName;
    private final PatronRole role;

    public Patron(String patronId, String fullName, PatronRole role) {
        if (patronId == null || patronId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron ID must not be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Patron full name must not be empty.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Patron role must not be null.");
        }
        this.patronId = patronId.trim();
        this.fullName = fullName.trim();
        this.role = role;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getFullName() {
        return fullName;
    }

    public PatronRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return patronId + " - " + fullName + " (" + role + ")";
    }
}
