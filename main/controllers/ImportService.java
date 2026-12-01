package controllers;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import models.*;

//Imports a file on a background thread so GUI doesn't freeze.
//The store is only touched at the very end, so cancelling leaves nothing behind.
//Implements P4's FileImporter so the import UI can use it directly.
public class ImportService implements FileImporter {
    static final int CHUNK = 64 * 1024;
    static final long MAX_BYTES = 200L * 1024 * 1024;

    private final DocumentStore store;
    private final ExecutorService pool;

    public ImportService(DocumentStore store)
    {
        this(store, 4);
    }

    public ImportService(DocumentStore store, int threads)
    {
        this.store = Objects.requireNonNull(store);
        AtomicInteger n = new AtomicInteger();
        this.pool = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "import-" + n.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
    }

    //Returns right away; use the task to cancel
    public ImportTask start(Path source, String title, ImportListener listener)
    {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(listener, "listener");
        if(title == null || title.trim().isEmpty())
        {
            throw new IllegalArgumentException("title can't be blank");
        }
        ImportJob job = new ImportJob(source, title.trim(), listener);
        pool.execute(job);
        return job;
    }

    //FileImporter version for P4's import UI: same import, P4's listener methods.
    @Override
    public FileImporter.Job start(Path source, String title, FileImporter.Listener listener)
    {
        Objects.requireNonNull(listener, "listener");
        return start(source, title, new ImportListener()
        {
            @Override public void onProgress(int percent) { listener.progress(percent); }
            @Override public void onDone(Document document) { listener.finished(); }
            @Override public void onCancelled() { listener.cancelled(); }
            @Override public void onFailed(Exception error)
            {
                listener.failed(error.getMessage() != null ? error.getMessage() : error.toString());
            }
        });
    }

    public void shutdown()
    {
        pool.shutdown();
    }

    //One import: does the work and is the handle for cancelling.
    private final class ImportJob implements Runnable, ImportTask
    {
        private final Path source;
        private final String title;
        private final ImportListener listener;
        private volatile boolean cancelled;
        private int lastPercent = -1;

        ImportJob(Path source, String title, ImportListener listener)
        {
            this.source = source;
            this.title = title;
            this.listener = listener;
        }

        @Override public void cancel()
        {
            cancelled = true;
        }

        @Override public boolean isCancelled()
        {
            return cancelled;
        }

        @Override
        public void run()
        {
            try {
                if (cancelled)
                {
                    finishCancelled(); return;
                }
                report(0);

                long total = Files.size(source);
                if (total > MAX_BYTES) throw new IOException("File is too large (limit " + (MAX_BYTES >> 20) + " MB)");

                byte[] data = new byte[(int) total];
                int filled = 0;
                try (InputStream in = Files.newInputStream(source)) {
                    while (filled < data.length)
                    {
                        if (cancelled)
                        {
                            finishCancelled(); return;
                        }
                        int n = in.read(data, filled, Math.min(CHUNK, data.length - filled));
                        if (n < 0) break;   // file shrank while reading
                        filled += n;
                        report((int) Math.min(99, filled * 100L / Math.max(1, total)));
                    }
                }
                if (filled < data.length) throw new IOException("File changed while being read");
                if (cancelled) { finishCancelled(); return; }

                Document doc = store.put(title, new String(data, StandardCharsets.ISO_8859_1));
                report(100);
                safely(() -> listener.onDone(doc));
            } catch (Exception e) {
                safely(() -> listener.onFailed(e));
            }
        }

        private void finishCancelled()
        {
            safely(listener::onCancelled);
        }

        //only reports when percent went up
        private void report(int percent)
        {
            if (percent > lastPercent)
            {
                lastPercent = percent;
                safely(() -> listener.onProgress(percent));
            }
        }

        //listener that throws must not stop the import
        private void safely(Runnable r)
        {
            try
            {
                r.run();
            } catch (RuntimeException ignored) {

            }
        }
    }
}