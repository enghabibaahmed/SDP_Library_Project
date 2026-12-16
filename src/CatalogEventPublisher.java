import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CatalogEventPublisher implements CatalogSubject{
    private final List<CatalogEventListener> observers;
    private String latestEventType;
    private String latestResourceCode;
    private String latestPatronId;
    private String latestMessage;
    private LocalDateTime latestTimestamp;

    public CatalogEventPublisher() { this.observers = new ArrayList<>(); }

    @Override
    public void registerObserver(CatalogEventListener observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer must not be null.");
        }
        if (observers.contains(observer)) {
            throw new IllegalArgumentException("Observer is already registered.");
        }
        observers.add(observer);
    }

    @Override
    public void removeObserver(CatalogEventListener observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer must not be null.");
        }
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        // Snapshot to avoid ConcurrentModificationException (unsubscribing while notify loop is running)
        List<CatalogEventListener> snapshot = new ArrayList<>(observers);
        for (int i = 0; i < snapshot.size(); i++) {
            snapshot.get(i).update(
                    latestEventType,
                    latestResourceCode,
                    latestPatronId,
                    latestMessage,
                    latestTimestamp);
        }
    }

    // Method to publish an event and notify observers (used by CirculationDisk)
    public void publishEvent(String eventType, String resourceCode, String patronId, String message) {
        if (eventType == null || eventType.trim().isEmpty()) {
            throw new IllegalArgumentException("Event type must not be empty.");
        }
        this.latestEventType = eventType.trim();
        this.latestResourceCode = resourceCode;
        this.latestPatronId = patronId;
        this.latestMessage = message;
        this.latestTimestamp = LocalDateTime.now();
        notifyObservers();
    }
}
