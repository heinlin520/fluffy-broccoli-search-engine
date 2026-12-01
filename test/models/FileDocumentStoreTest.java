package models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

import static org.junit.jupiter.api.Assertions.*;


class FileDocumentStoreTest {
    @TempDir
    Path dir;

    //counts foiles in docs/ ending with .txt or .tmp
    private long fileCount(String suffix) throws IOException {
        try (Stream<Path> s = Files.list(dir.resolve("docs"))) {
            return s.filter(p -> p.toString().endsWith(suffix)).count();
        }
    }

    //Document is still present after closing and reopening the store
    @Test
    void putDocumentSurvivesReopen() throws Exception {
        FileDocumentStore a = new FileDocumentStore(dir);
        a.put("Notes", "Hello World");

        FileDocumentStore b = new FileDocumentStore(dir);
        assertEquals(1, b.getAll().size());
        Document d = b.findByTitle("Notes").orElseThrow();
        assertEquals("Hello World", d.getText());
    }

    //Same title imported twice: one document, one file on disk.
    @Test
    void sameTitleTwiceKeepsOneDocumentAndOneFile() throws Exception {
        FileDocumentStore s = new FileDocumentStore(dir);
        s.put("A", "first");
        s.put("A", "second");
        assertEquals(1, s.getAll().size());
        assertEquals("second", s.findByTitle("A").orElseThrow().getText());
        assertEquals(1, fileCount(".txt"));
    }

    //Race condition: two imports with the same title finishing at the same time
    @Test
    void concurrentPutsOfSameTitleLeaveExactlyOne() throws Exception {
        FileDocumentStore s = new FileDocumentStore(dir);
        int n = 8;
        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < n; i++)
        {
            final int k = i;
            futures.add(pool.submit(() -> {go.await(); return s.put("same", "v" + k);}));
        }
        go.countDown();
        for(Future<?> f : futures) f.get(10, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(1, s.getAll().size());
        assertEquals(1, fileCount(".txt"));
        assertEquals(0, fileCount(".tmp"));
        String winner = s.findByTitle("same").orElseThrow().getText();
        assertEquals(winner, new FileDocumentStore(dir).findByTitle("same").orElseThrow().getText());
    }

    //Race condition: app closes in the middle of a save.
    @Test
    void leftoverTempFilesAndOrphansCleanedAtStartup() throws Exception {
        FileDocumentStore s = new FileDocumentStore(dir);
        s.put("keep", "k");
        Files.writeString(dir.resolve("docs").resolve("crash.txt.tmp"), "partial");
        Files.writeString(dir.resolve("index.tsv.tmp"), "partial");
        Files.writeString(dir.resolve("docs").resolve("orphan.txt"), "never indexed");
        FileDocumentStore again = new FileDocumentStore(dir);
        assertEquals(1, again.getAll().size());
        assertEquals(0, fileCount(".tmp"));
        assertEquals(1, fileCount(".txt"));
        assertFalse(Files.exists(dir.resolve("index.tsv.tmp")));
    }
}