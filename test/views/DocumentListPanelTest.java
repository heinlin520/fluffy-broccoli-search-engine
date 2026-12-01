package views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import javax.swing.SwingUtilities;
import models.InMemoryDocumentStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentListPanelTest {

    private final InMemoryDocumentStore store = new InMemoryDocumentStore();
    private DocumentListPanel panel;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> panel = new DocumentListPanel(store));
    }

    /** Waits until the GUI thread has run everything queued so far. */
    private void waitForGui() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
    }

    @Test
    void startsEmpty() {
        assertTrue(panel.getTitles().isEmpty());
    }

    @Test
    void listsDocumentsSortedByTitle() throws Exception {
        store.put("banana", "");
        store.put("Cherry", "");
        store.put("apple", "");
        waitForGui();
        assertEquals(List.of("apple", "banana", "Cherry"), panel.getTitles());
    }

    @Test
    void showsDocumentsThatWereStoredBeforeThePanelExisted() throws Exception {
        store.put("Early", "text");
        SwingUtilities.invokeAndWait(() -> panel = new DocumentListPanel(store));
        assertEquals(List.of("Early"), panel.getTitles());
    }

    @Test
    void updatesWhenTheStoreChangesOnABackgroundThread() throws Exception {
        Thread worker = new Thread(() -> store.put("Notes", "text"));
        worker.start();
        worker.join();
        waitForGui();
        assertEquals(List.of("Notes"), panel.getTitles());
    }

    @Test
    void checkedBoxesSurviveAStoreChange() throws Exception {
        store.put("A", "");
        store.put("B", "");
        waitForGui();
        SwingUtilities.invokeAndWait(
                () -> panel.getTableModel().setValueAt(true, 1, DocumentTableModel.DELETE_COLUMN));

        store.put("C", "");
        waitForGui();

        assertEquals(List.of("B"), panel.getTableModel().getCheckedTitles());
    }
}