package views;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JList;
import javax.swing.JScrollPane;
import org.junit.jupiter.api.Test;

class DeleteConfirmDialogTest {

    private static List<String> titles(int count) {
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            titles.add("Document " + i);
        }
        return titles;
    }

    private static JList<?> listIn(JScrollPane scrollPane) {
        return (JList<?>) scrollPane.getViewport().getView();
    }

    @Test
    void messageCountsTheDocuments() {
        assertEquals("Delete 1 document?", DeleteConfirmDialog.message(1));
        assertEquals("Delete 3 documents?", DeleteConfirmDialog.message(3));
    }

    @Test
    void listsEveryTitleToBeDeleted() {
        JScrollPane scrollPane = DeleteConfirmDialog.createTitleScrollPane(titles(1000));
        JList<?> list = listIn(scrollPane);
        assertEquals(1000, list.getModel().getSize());
        assertEquals("Document 0", list.getModel().getElementAt(0));
        assertEquals("Document 999", list.getModel().getElementAt(999));
    }

    @Test
    void dialogStaysTheSameSizeNoMatterHowManyTitles() {
        JScrollPane twenty = DeleteConfirmDialog.createTitleScrollPane(titles(20));
        JScrollPane thousand = DeleteConfirmDialog.createTitleScrollPane(titles(1000));
        assertEquals(twenty.getPreferredSize(), thousand.getPreferredSize());
    }
}