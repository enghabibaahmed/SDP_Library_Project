public interface CatalogEventListener {
    public void update(
            String eventType,
            String resourceCode,
            String patronId,
            String message,
            java.time.LocalDateTime timestamp);
}
