package views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import models.Document;
import org.junit.jupiter.api.Test;

class DocumentTableModelTest {

    private final DocumentTableModel model = new DocumentTableModel();

    @Test
    void hasTitlePreviewAndDeleteColumns() {
        assertEquals(3, model.getColumnCount());
        assertEquals("Title", model.getColumnName(DocumentTableModel.TITLE_COLUMN));
        assertEquals("Preview", model.getColumnName(DocumentTableModel.PREVIEW_COLUMN));
        assertEquals("Delete", model.getColumnName(DocumentTableModel.DELETE_COLUMN));
        assertEquals(Boolean.class, model.getColumnClass(DocumentTableModel.DELETE_COLUMN));
    }

    @Test
    void showsOneRowPerDocumentInTheGivenOrder() {
        model.setDocuments(List.of(new Document("apple", "a"), new Document("banana", "b")));
        assertEquals(2, model.getRowCount());
        assertEquals("apple", model.getValueAt(0, DocumentTableModel.TITLE_COLUMN));
        assertEquals("banana", model.getValueAt(1, DocumentTableModel.TITLE_COLUMN));
    }

    @Test
    void shortTextIsShownInFull() {
        model.setDocuments(List.of(new Document("short", "hello")));
        assertEquals("hello", model.getValueAt(0, DocumentTableModel.PREVIEW_COLUMN));
    }

    @Test
    void previewIsCappedAt500Characters() {
        String text = "a".repeat(499) + "b" + "c".repeat(500);
        model.setDocuments(List.of(new Document("long", text)));
        String preview = (String) model.getValueAt(0, DocumentTableModel.PREVIEW_COLUMN);
        assertEquals(500, preview.length());
        assertTrue(preview.endsWith("b"));
    }

    @Test
    void onlyTheDeleteColumnIsEditable() {
        model.setDocuments(List.of(new Document("A", "")));
        assertFalse(model.isCellEditable(0, DocumentTableModel.TITLE_COLUMN));
        assertFalse(model.isCellEditable(0, DocumentTableModel.PREVIEW_COLUMN));
        assertTrue(model.isCellEditable(0, DocumentTableModel.DELETE_COLUMN));
    }

    @Test
    void deleteBoxStartsUncheckedAndCanBeChecked() {
        model.setDocuments(List.of(new Document("A", ""), new Document("B", "")));
        assertEquals(Boolean.FALSE, model.getValueAt(1, DocumentTableModel.DELETE_COLUMN));
        assertTrue(model.getCheckedTitles().isEmpty());

        model.setValueAt(true, 1, DocumentTableModel.DELETE_COLUMN);

        assertEquals(Boolean.TRUE, model.getValueAt(1, DocumentTableModel.DELETE_COLUMN));
        assertEquals(List.of("B"), model.getCheckedTitles());
    }

    @Test
    void checkedBoxesSurviveARefresh() {
        model.setDocuments(List.of(new Document("A", ""), new Document("B", "")));
        model.setValueAt(true, 1, DocumentTableModel.DELETE_COLUMN);

        model.setDocuments(List.of(new Document("A", ""), new Document("B", ""), new Document("C", "")));

        assertEquals(List.of("B"), model.getCheckedTitles());
    }

    @Test
    void checkMarkIsForgottenWhenTheDocumentDisappears() {
        model.setDocuments(List.of(new Document("A", "")));
        model.setValueAt(true, 0, DocumentTableModel.DELETE_COLUMN);

        model.setDocuments(List.of());
        model.setDocuments(List.of(new Document("A", "")));

        assertEquals(Boolean.FALSE, model.getValueAt(0, DocumentTableModel.DELETE_COLUMN));
    }
}