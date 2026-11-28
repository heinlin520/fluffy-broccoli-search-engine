package models;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Keeps all documents, one per title. Implementations must be thread-safe. */
public interface DocumentStore {

    /** Adds a document, replacing any document with the same title. */
    Document put(String title, String text) throws IOException;

    Optional<Document> findByTitle(String title);

    /** A sorted copy of all documents; later changes to the store do not affect it. */
    List<Document> getAll();

    void delete(Collection<String> titles) throws IOException;

    void addListener(StoreListener listener);

    void removeListener(StoreListener listener);
}
