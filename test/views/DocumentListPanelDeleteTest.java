package views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;
import models.Document;
import models.InMemoryDocumentStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentListPanelDeleteTest {

    private final InMemoryDocumentStore store = new InMemoryDocumentStore();
    private DocumentListPanel panel;

    @BeforeEach
    void setUp() throws Exception {
        store.put("A", "");
        store.put("B", "");
        store.put("C", "");
        SwingUtilities.invokeAndWait(() -> panel = new DocumentListPanel(store));
    }

    private void onGui(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private void checkRow(int row) throws Exception {
        onGui(() -> panel.getTableModel().setValueAt(true, row, DocumentTableModel.DELETE_COLUMN));
    }

    private void clickDelete() throws Exception {
        onGui(() -> panel.getDeleteButton().doClick());
    }

    private List<String> shownTitles() throws Exception {
        List<String> shown = new ArrayList<>();
        onGui(() -> shown.addAll(panel.getTitles()));
        return shown;
    }

    /** Deleting happens in the background, so wait (up to 5 seconds) for the list to settle. */
    private void awaitShown(List<String> expected) throws Exception {
        for (int i = 0; i < 250 && !shownTitles().equals(expected); i++) {
            Thread.sleep(20);
        }
        assertEquals(expected, shownTitles());
    }

    private List<String> storedTitles() {
        return store.getAll().stream().map(Document::getTitle).toList();
    }

    @Test
    void confirmedDeleteRemovesCheckedDocumentsFromStoreAndList() throws Exception {
        List<String> asked = new ArrayList<>();
        panel.setDeleteConfirmer(titles -> {
            asked.addAll(titles);
            return true;
        });
        checkRow(1);

        clickDelete();

        awaitShown(List.of("A", "C"));
        assertEquals(List.of("B"), asked);
        assertEquals(List.of("A", "C"), storedTitles());
    }

    @Test
    void decliningKeepsEveryDocument() throws Exception {
        panel.setDeleteConfirmer(titles -> false);
        checkRow(0);

        clickDelete();

        assertEquals(List.of("A", "B", "C"), storedTitles());
        awaitShown(List.of("A", "B", "C"));
    }

    @Test
    void nothingCheckedMeansNoConfirmationAndNoDelete() throws Exception {
        AtomicBoolean asked = new AtomicBoolean();
        panel.setDeleteConfirmer(titles -> {
            asked.set(true);
            return true;
        });

        clickDelete();

        assertFalse(asked.get());
        assertEquals(List.of("A", "B", "C"), storedTitles());
    }
}