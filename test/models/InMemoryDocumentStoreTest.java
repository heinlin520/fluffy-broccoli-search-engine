package models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryDocumentStoreTest {

    private final InMemoryDocumentStore store = new InMemoryDocumentStore();

    private List<String> titles() {
        return store.getAll().stream().map(Document::getTitle).toList();
    }

    @Test
    void sameTitleReplacesOldDocument() {
        store.put("Notes", "old");
        store.put(" Notes", "new");
        assertEquals(List.of("Notes"), titles());
        assertEquals("new", store.findByTitle("Notes").orElseThrow().getText());
    }

    @Test
    void getAllIsSortedByTitle() {
        store.put("banana", "");
        store.put("Cherry", "");
        store.put("apple", "");
        assertEquals(List.of("apple", "banana", "Cherry"), titles());
    }

    @Test
    void getAllIsACopy() {
        store.put("A", "");
        List<Document> copy = store.getAll();
        store.delete(List.of("A"));
        assertEquals(1, copy.size());
        assertTrue(store.getAll().isEmpty());
    }

    @Test
    void listenersAreToldAboutChanges() {
        List<String> calls = new ArrayList<>();
        StoreListener listener = () -> calls.add("changed");
        store.addListener(listener);
        store.put("A", "");
        store.delete(List.of("A"));
        store.removeListener(listener);
        store.put("B", "");
        assertEquals(2, calls.size());
    }

    @Test
    void parallelPutsKeepOneDocumentPerTitle() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            int id = t;
            threads.add(new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    store.put("shared", "from " + id);
                    store.put("own " + id, "");
                }
            }));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(9, titles().size()); // "shared" + 8 "own N"
    }
}
