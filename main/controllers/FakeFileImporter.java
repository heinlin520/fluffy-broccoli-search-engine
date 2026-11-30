package controllers;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A FileImporter for tests: copies nothing, and the test decides how each import goes. */
public class FakeFileImporter implements FileImporter {

    private final List<FakeJob> started = new CopyOnWriteArrayList<>();

    @Override
    public Job start(Path file, String title, Listener listener) {
        FakeJob job = new FakeJob(file, title, listener);
        started.add(job);
        return job;
    }

    public List<FakeJob> getStarted() {
        return List.copyOf(started);
    }

    public FakeJob last() {
        return started.get(started.size() - 1);
    }

    /** One import started on the fake. The test calls the methods below to play out what happens to it. */
    public static class FakeJob implements Job {

        private final Path file;
        private final String title;
        private final Listener listener;
        private volatile boolean cancelled;

        FakeJob(Path file, String title, Listener listener) {
            this.file = file;
            this.title = title;
            this.listener = listener;
        }

        public Path getFile() {
            return file;
        }

        public String getTitle() {
            return title;
        }

        public boolean isCancelled() {
            return cancelled;
        }

        public void reportProgress(int percent) {
            listener.progress(percent);
        }

        public void finish() {
            listener.finished();
        }

        public void fail(String message) {
            listener.failed(message);
        }

        /** Like the real service, a cancelled import reports that it was cancelled. */
        @Override
        public void cancel() {
            cancelled = true;
            listener.cancelled();
        }
    }
}