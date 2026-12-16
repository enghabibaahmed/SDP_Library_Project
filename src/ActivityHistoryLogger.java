import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// This observer records every catalog event in chronological order as formatted, timestamped audit strings.
public class ActivityHistoryLogger implements CatalogEventListener {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final CatalogSubject subject;
    private final List<String> entries; // storage (instead of DB)

    public ActivityHistoryLogger(CatalogSubject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("CatalogSubject must not be null.");
        }
        this.subject = subject;
        this.entries = new ArrayList<>();
        this.subject.registerObserver(this);
    }

    @Override
    public void update(
            String eventType,
            String resourceCode,
            String patronId,
            String message,
            LocalDateTime timestamp) {
        String timeStr = timestamp != null ? timestamp.format(TIME_FORMAT) : "N/A";
        String resPart = resourceCode != null ? resourceCode : "-";
        String patronPart = patronId != null ? patronId : "-";

        String entry = "[" + timeStr + "] [" + eventType + "] resource=" + resPart
                + " | patron=" + patronPart + " | " + message;
        entries.add(entry);
    }

    // Shows a read-only view of the entries
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    // option to subscribe/unsubscribe
    public void subscribe() { subject.registerObserver(this); }
    public void unsubscribe() { subject.removeObserver(this); }
}
