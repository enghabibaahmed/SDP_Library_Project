package campuslibrary.observer;

public interface CatalogSubject {
    void registerObserver(CatalogObserver observer);
    void removeObserver(CatalogObserver observer);
    void notifyObservers();
}
