package views;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.table.AbstractTableModel;
import models.Document;

/** Table data for the document list: title, a short preview, and a delete checkbox. */
public class DocumentTableModel extends AbstractTableModel {

    public static final int TITLE_COLUMN = 0;
    public static final int PREVIEW_COLUMN = 1;
    public static final int DELETE_COLUMN = 2;
    public static final int PREVIEW_LENGTH = 500;

    private static final String[] COLUMN_NAMES = {"Title", "Preview", "Delete"};

    private List<Document> documents = List.of();
    private final Set<String> checkedTitles = new HashSet<>();

    /** Shows these documents, in this order. Must be called on the GUI thread. */
    public void setDocuments(List<Document> newDocuments) {
        documents = List.copyOf(newDocuments);
        Set<String> titles = documents.stream().map(Document::getTitle).collect(Collectors.toSet());
        checkedTitles.retainAll(titles);
        fireTableDataChanged();
    }

    /** Titles of the documents whose delete box is checked, in table order. */
    public List<String> getCheckedTitles() {
        return documents.stream()
                .map(Document::getTitle)
                .filter(checkedTitles::contains)
                .toList();
    }

    @Override
    public int getRowCount() {
        return documents.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == DELETE_COLUMN ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column == DELETE_COLUMN;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Document document = documents.get(row);
        return switch (column) {
            case TITLE_COLUMN -> document.getTitle();
            case PREVIEW_COLUMN -> preview(document.getText());
            case DELETE_COLUMN -> checkedTitles.contains(document.getTitle());
            default -> throw new IllegalArgumentException("No such column: " + column);
        };
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        if (column != DELETE_COLUMN) {
            return;
        }
        String title = documents.get(row).getTitle();
        if ((Boolean) value) {
            checkedTitles.add(title);
        } else {
            checkedTitles.remove(title);
        }
        fireTableCellUpdated(row, column);
    }

    private static String preview(String text) {
        return text.length() <= PREVIEW_LENGTH ? text : text.substring(0, PREVIEW_LENGTH);
    }
}