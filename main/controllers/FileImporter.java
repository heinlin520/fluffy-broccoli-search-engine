package controllers;

import java.nio.file.Path;

/**
 * Copies a file into the document store in the background. The import UI depends on this
 * interface only, so it can be tested with a fake and plugged into the real import service later.
 */
public interface FileImporter {

    /** Starts importing {@code file} under {@code title} and returns at once. */
    Job start(Path file, String title, Listener listener);

    /** An import that is running. */
    interface Job {

        /** Stops the import. No partial document or file is left behind. */
        void cancel();
    }

    /**
     * Told how an import is going. Exactly one of {@code finished}, {@code failed} or
     * {@code cancelled} is called, last. May be called on a background thread, so Swing
     * listeners must use SwingUtilities.invokeLater before touching the GUI.
     */
    interface Listener {

        /** How much of the file is copied, from 0 to 100. */
        void progress(int percent);

        void finished();

        void failed(String message);

        void cancelled();
    }
}