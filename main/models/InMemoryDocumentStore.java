package models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** A store that keeps documents in memory only. Used by tests and until FileDocumentStore exists. */
public class InMemoryDocumentStore implements DocumentStore {

    private final Map<String, Document> byTitle = new ConcurrentHashMap<>();
    private final List<StoreListener> listeners = new CopyOnWriteArrayList<>();

    @Override
    public Document put(String title, String text) {
        Document doc = new Document(title, text);
        byTitle.put(doc.getTitle(), doc);
        fireChanged();
        return doc;
    }

    @Override
    public Optional<Document> findByTitle(String title) {
        return Optional.ofNullable(byTitle.get(title.trim()));
    }

    @Override
    public List<Document> getAll() {
        List<Document> docs = new ArrayList<>(byTitle.values());
        docs.sort(Document.BY_TITLE);
        return docs;
    }

    @Override
    public void delete(Collection<String> titles) {
        for (String title : titles) {
            byTitle.remove(title.trim());
        }
        fireChanged();
    }

    @Override
    public void addListener(StoreListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(StoreListener listener) {
        listeners.remove(listener);
    }

    private void fireChanged() {
        for (StoreListener listener : listeners) {
            listener.storeChanged();
        }
    }
}
