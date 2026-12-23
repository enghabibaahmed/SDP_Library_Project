package campuslibrary.iterator;

import campuslibrary.state.LibraryResource;

public interface ResourceIterator {
    boolean hasNext();
    LibraryResource next();
}
