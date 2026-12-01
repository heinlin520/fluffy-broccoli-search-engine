package views;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Asks the user to confirm deleting documents, listing each title in a scroll pane. */
public final class DeleteConfirmDialog {

    static final int VISIBLE_ROWS = 10;
    private static final String WIDEST_TITLE = "W".repeat(40);

    private DeleteConfirmDialog() {
    }

    /** Shows the dialog and waits. Returns true only if the user chose Yes. */
    public static boolean confirm(Component parent, List<String> titles) {
        int choice = JOptionPane.showConfirmDialog(
                parent, createContent(titles), "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    static String message(int count) {
        return "Delete " + count + (count == 1 ? " document?" : " documents?");
    }

    /** A list of all titles that always shows {@value #VISIBLE_ROWS} rows and scrolls for the rest. */
    static JScrollPane createTitleScrollPane(List<String> titles) {
        JList<String> list = new JList<>(titles.toArray(new String[0]));
        list.setVisibleRowCount(VISIBLE_ROWS);
        list.setPrototypeCellValue(WIDEST_TITLE); // fixes the cell size, so the dialog size never depends on the titles
        return new JScrollPane(list);
    }

    private static JComponent createContent(List<String> titles) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel(message(titles.size())), BorderLayout.NORTH);
        panel.add(createTitleScrollPane(titles), BorderLayout.CENTER);
        return panel;
    }
}