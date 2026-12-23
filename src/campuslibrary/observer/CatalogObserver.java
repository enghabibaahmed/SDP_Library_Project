package campuslibrary.observer;

import java.time.LocalDateTime;

public interface CatalogObserver {
    void update(
            String eventType,
            String resourceCode,
            String patronId,
            String message,
            LocalDateTime timestamp);
}
