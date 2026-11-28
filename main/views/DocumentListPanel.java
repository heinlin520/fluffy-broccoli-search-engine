package views;

import java.awt.BorderLayout;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import models.Document;
import models.DocumentStore;

/** Placeholder (P4 replaces it): the list of document titles, kept up to date with the store. */
public class DocumentListPanel extends JPanel {

    private final DocumentStore store;
    private final DefaultListModel<String> titles = new DefaultListModel<>();

    public DocumentListPanel(DocumentStore store) {
        super(new BorderLayout());
        this.store = store;
        add(new JScrollPane(new JList<>(titles)));
        // The store may call this from a background thread; Swing must only be touched on the GUI thread.
        store.addListener(() -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    private void refresh() {
        titles.clear();
        for (Document doc : store.getAll()) {
            titles.addElement(doc.getTitle());
        }
    }

    public DefaultListModel<String> getTitles() {
        return titles;
    }
}
