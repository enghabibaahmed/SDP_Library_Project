package campuslibrary.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityHistoryLogger implements CatalogObserver {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final CatalogSubject subject;
    private final List<String> entries;

    // self registering
    public ActivityHistoryLogger(CatalogSubject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("CatalogSubject must not be null.");
        }
        this.subject = subject;
        this.entries = new ArrayList<>();
        this.subject.registerObserver(this);
    }

    public void subscribe() {
        subject.registerObserver(this);
    }

    public void unsubscribe() {
        subject.removeObserver(this);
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

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
