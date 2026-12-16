public interface CatalogSubject {
    void registerObserver(CatalogEventListener observer);
    void removeObserver(CatalogEventListener observer);
    void notifyObservers();
}
