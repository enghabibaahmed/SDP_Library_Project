import java.time.LocalDateTime;

public interface CatalogEventListener {
    void update(
            String eventType,
            String resourceCode,
            String patronId,
            String message,
            LocalDateTime timestamp);
}
