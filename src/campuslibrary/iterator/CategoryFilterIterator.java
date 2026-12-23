package campuslibrary.iterator;

import campuslibrary.mvc.model.ResourceCategory;
import campuslibrary.state.LibraryResource;

import java.util.List;
import java.util.NoSuchElementException;

public class CategoryFilterIterator implements ResourceIterator {
    private final LibraryResource[] items;
    private final ResourceCategory targetCategory;
    private int cursor;

    public CategoryFilterIterator(List<LibraryResource> catalog, ResourceCategory targetCategory) {
        if (catalog == null) {
            throw new IllegalArgumentException("Catalog list must not be null.");
        }
        if (targetCategory == null) {
            throw new IllegalArgumentException("Target category must not be null.");
        }
        this.items = catalog.toArray(new LibraryResource[0]);
        this.targetCategory = targetCategory;
        this.cursor = 0;
    }

    private void advanceToNextCategoryMatch() {
        while (cursor < items.length && items[cursor].getCategory() != targetCategory) {
            cursor++;
        }
    }

    @Override
    public boolean hasNext() {
        advanceToNextCategoryMatch();
        return cursor < items.length;
    }

    @Override
    public LibraryResource next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more resources matching category " + targetCategory + ".");
        }
        LibraryResource match = items[cursor];
        cursor++;
        return match;
    }
}
