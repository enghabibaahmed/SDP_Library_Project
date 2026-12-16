public interface CatalogSubject {
    public void registerObserver(CatalogEventListener observer);
    public void removeObserver(CatalogEventListener observer);
    public void notifyObservers();
}
