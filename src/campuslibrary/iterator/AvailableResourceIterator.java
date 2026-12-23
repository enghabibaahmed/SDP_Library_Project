package campuslibrary.iterator;

import campuslibrary.state.LibraryResource;

import java.util.List;
import java.util.NoSuchElementException;

public class AvailableResourceIterator implements ResourceIterator {
    private final LibraryResource[] items;
    private int cursor;

    public AvailableResourceIterator(List<LibraryResource> catalog) {
        if (catalog == null) {
            throw new IllegalArgumentException("Catalog list must not be null.");
        }
        this.items = catalog.toArray(new LibraryResource[0]);
        this.cursor = 0;
    }

    private void advanceToNextAvailable() {
        while (cursor < items.length && !items[cursor].isAvailable()) {
            cursor++;
        }
    }

    @Override
    public boolean hasNext() {
        advanceToNextAvailable();
        return cursor < items.length;
    }

    @Override
    public LibraryResource next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more available resources in catalog.");
        }
        LibraryResource match = items[cursor];
        cursor++;
        return match;
    }
}
