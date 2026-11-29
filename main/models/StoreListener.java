package models;

/**
 * Told when the documents in a store change. May be called on a background thread,
 * so Swing listeners must use SwingUtilities.invokeLater before touching the GUI.
 */
public interface StoreListener {
    void storeChanged();
}
