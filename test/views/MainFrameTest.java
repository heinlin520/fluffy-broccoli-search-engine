package views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import javax.swing.JMenu;
import javax.swing.SwingUtilities;
import models.InMemoryDocumentStore;
import models.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MainFrameTest {

    private final InMemoryDocumentStore store = new InMemoryDocumentStore();
    private MainFrame frame;

    @BeforeEach
    void setUp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        SwingUtilities.invokeAndWait(() -> frame = new MainFrame(store));
    }

    @Test
    void hasFileAndSearchMenus() {
        JMenu file = frame.getJMenuBar().getMenu(0);
        JMenu search = frame.getJMenuBar().getMenu(1);
        assertEquals("File", file.getText());
        assertEquals("Import", file.getItem(0).getText());
        assertEquals("Exit", file.getItem(1).getText());
        assertEquals("Search", search.getText());
        assertEquals("Search By", search.getItem(0).getText());
    }

    @Test
    void eachSearchOpensASelectedTabNamedAfterTheTerm() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.getSearchTabs().openSearch(new Query("first"));
            frame.getSearchTabs().openSearch(new Query(" second "));
        });
        SearchTabbedPane tabs = frame.getSearchTabs();
        assertEquals(2, tabs.getTabCount());
        assertEquals("second", tabs.getTitleAt(1));
        assertEquals(1, tabs.getSelectedIndex());
    }

    @Test
    void documentListUpdatesWhenStoreChangesOnBackgroundThread() throws Exception {
        Thread worker = new Thread(() -> store.put("Notes", "text"));
        worker.start();
        worker.join();
        SwingUtilities.invokeAndWait(() -> { }); // wait for queued GUI updates
        assertEquals("Notes", frame.getDocumentList().getTitles().get(0));
    }
}
