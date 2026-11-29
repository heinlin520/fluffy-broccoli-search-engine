package app;

import javax.swing.SwingUtilities;
import models.InMemoryDocumentStore;
import views.MainFrame;

/** Starts the app: creates the store and the main frame and connects them. */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame(new InMemoryDocumentStore()).setVisible(true));
    }
}
