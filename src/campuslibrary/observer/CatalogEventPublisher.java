package campuslibrary.observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CatalogEventPublisher implements CatalogSubject {
    private final List<CatalogObserver> observers;
    private String latestEventType;
    private String latestResourceCode;
    private String latestPatronId;
    private String latestMessage;
    private LocalDateTime latestTimestamp;

    public CatalogEventPublisher() {
        this.observers = new ArrayList<>();
    }

    // Register: rejects null and duplicates
    @Override
    public void registerObserver(CatalogObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer must not be null.");
        }
        if (observers.contains(observer)) {
            throw new IllegalArgumentException("Observer is already registered.");
        }
        observers.add(observer);
    }

    // Remove: rejects null
    @Override
    public void removeObserver(CatalogObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer must not be null.");
        }
        observers.remove(observer);
    }

    // Push event to all observers
    @Override
    public void notifyObservers() {
        // iterate over a copy of observers to avoid ConcurrentModificationException (calling unsubscribe inside update)
        for (CatalogObserver observer : List.copyOf(observers)) {
            observer.update(
                    latestEventType,
                    latestResourceCode,
                    latestPatronId,
                    latestMessage,
                    latestTimestamp);
        }
    }
    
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

    public int getObserverCount() {
        return observers.size();
    }

    public String getLatestEventType() {
        return latestEventType;
    }

    public String getLatestResourceCode() {
        return latestResourceCode;
    }

    public String getLatestPatronId() {
        return latestPatronId;
    }

    public String getLatestMessage() {
        return latestMessage;
    }

    public LocalDateTime getLatestTimestamp() {
        return latestTimestamp;
    }
}
