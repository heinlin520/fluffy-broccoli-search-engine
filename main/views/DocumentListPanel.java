package views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import models.DocumentStore;

/** The left side of the main frame: all documents in a table, kept up to date with the store. */
public class DocumentListPanel extends JPanel {

    private final DocumentStore store;
    private final DocumentTableModel tableModel = new DocumentTableModel();

    public DocumentListPanel(DocumentStore store) {
        super(new BorderLayout());
        this.store = store;
        add(new JScrollPane(createTable()), BorderLayout.CENTER);
        // The store may call this from a background thread; Swing must only be touched on the GUI thread.
        store.addListener(() -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    private JTable createTable() {
        JTable table = new JTable(tableModel);
        table.getColumnModel().getColumn(DocumentTableModel.TITLE_COLUMN).setPreferredWidth(120);
        table.getColumnModel().getColumn(DocumentTableModel.PREVIEW_COLUMN).setPreferredWidth(300);
        table.getColumnModel().getColumn(DocumentTableModel.DELETE_COLUMN).setPreferredWidth(50);
        return table;
    }

    private void refresh() {
        tableModel.setDocuments(store.getAll());
    }

    /** The titles currently shown, top to bottom. */
    public List<String> getTitles() {
        List<String> titles = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            titles.add((String) tableModel.getValueAt(row, DocumentTableModel.TITLE_COLUMN));
        }
        return titles;
    }

    DocumentTableModel getTableModel() {
        return tableModel;
    }
}