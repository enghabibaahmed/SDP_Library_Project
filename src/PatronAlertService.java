import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// This observer filters for events that belong to a patron and prepares notifications for the UI w/out printing direct.
public class PatronAlertService implements CatalogEventListener {
    private final CatalogSubject subject;
    private final List<String> allAlerts; // full history
    private final List<String> pendingAlerts;

    public PatronAlertService(CatalogSubject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("CatalogSubject must not be null.");
        }
        this.subject = subject;
        this.allAlerts = new ArrayList<>();
        this.pendingAlerts = new ArrayList<>();
        this.subject.registerObserver(this);
    }

    @Override
    public void update(
            String eventType,
            String resourceCode,
            String patronId,
            String message,
            LocalDateTime timestamp) {
        // Must be patron related event
        if (patronId == null || patronId.trim().isEmpty()) return;
        String notice;
        if ("HOLD_READY".equals(eventType)) {
            notice = "ALERT -> Patron " + patronId + ": Your hold on " + resourceCode
                    + " is now READY FOR PICKUP on the hold shelf (" + message + ")";
        } else if ("CHECKOUT".equals(eventType)) {
            notice = "NOTICE -> Patron " + patronId + ": Checkout confirmed for " + resourceCode
                    + " (" + message + ")";
        } else if ("RETURN".equals(eventType)) {
            notice = "NOTICE -> Patron " + patronId + ": Return confirmed for " + resourceCode
                    + " (" + message + ")";
        } else if ("HOLD_PLACED".equals(eventType)) {
            notice = "NOTICE -> Patron " + patronId + ": Hold queued for " + resourceCode
                    + " (" + message + ")";
        } else if ("HOLD_CANCELLED".equals(eventType)) {
            notice = "NOTICE -> Patron " + patronId + ": Hold cancelled for " + resourceCode
                    + " (" + message + ")";
        } else {
            notice = "INFO -> Patron " + patronId + ": " + message;
        }
        allAlerts.add(notice);
        pendingAlerts.add(notice);
    }

    // Returns a list of pending alerts for the patron. This list is cleared after retrieval.
    public List<String> drainPendingAlerts() {
        List<String> drained = new ArrayList<>(pendingAlerts);
        pendingAlerts.clear();
        return drained;
    }

    // give a read-only view of all alerts
    public List<String> getAllAlerts() {
        return Collections.unmodifiableList(allAlerts);
    }

    // options to subscribe or unsubscribe
    public void subscribe() {
        subject.registerObserver(this);
    }
    public void unsubscribe() {
        subject.removeObserver(this);
    }
}
