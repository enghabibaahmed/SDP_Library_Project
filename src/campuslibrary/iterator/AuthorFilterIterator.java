package campuslibrary.iterator;

import campuslibrary.state.LibraryResource;

import java.util.List;
import java.util.NoSuchElementException;

public class AuthorFilterIterator implements ResourceIterator {
    private final LibraryResource[] items;
    private final String authorKeywordLower;
    private int cursor;

    public AuthorFilterIterator(List<LibraryResource> catalog, String authorKeyword) {
        if (catalog == null) {
            throw new IllegalArgumentException("Catalog list must not be null.");
        }
        if (authorKeyword == null || authorKeyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Author keyword must not be empty.");
        }
        this.items = catalog.toArray(new LibraryResource[0]);
        this.authorKeywordLower = authorKeyword.trim().toLowerCase();
        this.cursor = 0;
    }

    private void advanceToNextAuthorMatch() {
        while (cursor < items.length
                && !items[cursor].getAuthor().toLowerCase().contains(authorKeywordLower)) {
            cursor++;
        }
    }

    @Override
    public boolean hasNext() {
        advanceToNextAuthorMatch();
        return cursor < items.length;
    }

    @Override
    public LibraryResource next() {
        if (!hasNext()) {
            throw new NoSuchElementException(
                    "No more resources matching author keyword '" + authorKeywordLower + "'.");
        }
        LibraryResource match = items[cursor];
        cursor++;
        return match;
    }
}
