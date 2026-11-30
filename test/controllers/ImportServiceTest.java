package controllers;

import models.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

import static org.junit.jupiter.api.Assertions.*;

class ImportServiceTest {
    @TempDir Path dir;
    FileDocumentStore store;
    ImportService service;

    @BeforeEach
    void setUp() throws IOException
    {
        store = new FileDocumentStore(dir.resolve("data"));
        service = new ImportService(store);
    }

    @AfterEach
    void tearDown()
    {
        service.shutdown();
    }

    //Stands in for GUI: records the result; await() waits for it
    static class Recorder implements ImportListener
    {
        final CountDownLatch finished = new CountDownLatch(1);
        volatile CountDownLatch holdAtStart;
        volatile String outcome;
        volatile Document doc;

        public void onProgress(int p) {
            CountDownLatch hold = holdAtStart;
            if (p == 0 && hold != null)
            {
                try { hold.await(10, TimeUnit.SECONDS); } catch (InterruptedException ignored) { }
            }
        }
        public void onDone(Document d)
        {
            doc = d; outcome = "done"; finished.countDown();
        }
        public void onCancelled() { outcome = "cancelled"; finished.countDown(); }
        public void onFailed(Exception e) { outcome = "failed: " + e; finished.countDown(); }

        void await() throws InterruptedException {
            assertTrue(finished.await(20, TimeUnit.SECONDS), "import did not finish");
        }
    }

    //makes a file of printable ASCII
    private Path makeFile(String name, int bytes) throws IOException {
        byte[] b = new byte[bytes];
        new Random(42).nextBytes(b);
        for (int i = 0; i < b.length; i++) b[i] = (byte) (32 + (b[i] & 0x3F));
        Path p = dir.resolve(name);
        Files.write(p, b);
        return p;
    }

    //counts the files the store has on disk
    private long storedFiles() throws IOException {
        try (Stream<Path> s = Files.list(dir.resolve("data").resolve("docs"))) {
            return s.count();
        }
    }

    //Editing the original file after import doesn't chnage the stored copy
    @Test
    void editingTheOriginalAfterImportDoesNotChangeTheStoredCopy() throws Exception {
        Path src = dir.resolve("orig.txt");
        Files.writeString(src, "original text");
        Recorder r = new Recorder();
        service.start(src, "orig", r);
        r.await();
        assertEquals("done", r.outcome);

        Files.writeString(src, "EDITED");   // change, then delete, the original
        Files.delete(src);

        assertEquals("original text", store.findByTitle("orig").orElseThrow().getText());
        FileDocumentStore reopened = new FileDocumentStore(dir.resolve("data"));
        assertEquals("original text", reopened.findByTitle("orig").orElseThrow().getText());
    }

    //8 imports at once(same and different titles) give the right result.
    @Test
    void eightConcurrentImportsGiveTheCorrectResult() throws Exception
    {
        List<Recorder> recorders = new ArrayList<>();
        for (int i = 0; i < 4; i++)
        {
            Recorder r = new Recorder();
            recorders.add(r);
            service.start(makeFile("d" + i + ".txt", 200_000), "distinct" + i, r);
        }
        for (int i = 0; i < 4; i++)
        {
            Recorder r = new Recorder();
            recorders.add(r);
            service.start(makeFile("s" + i + ".txt", 200_000 + i), "shared", r);
        }
        for (Recorder r : recorders)
        {
            r.await();
            assertEquals("done", r.outcome);
        }
        assertEquals(5, store.getAll().size());
        assertEquals(5, storedFiles());
    }

    //Cancelled import leaves no partial document or file.
    @Test
    void cancelledImportLeavesNoDocumentAndNoFile() throws Exception
    {
        Recorder r = new Recorder();
        r.holdAtStart = new CountDownLatch(1);
        ImportTask task = service.start(makeFile("big.txt", 1024 * 1024), "cancelme", r);
        task.cancel();
        r.holdAtStart.countDown();
        r.await();

        assertEquals("cancelled", r.outcome);
        assertFalse(store.findByTitle("cancelme").isPresent());
        assertEquals(0, store.getAll().size());
        assertEquals(0, storedFiles());
    }

    //Bytes are preserved exactly. Also measures the 5 MB import time for goals.md
    @Test
    void importedBytesArePreservedExactly() throws Exception
    {
        Path src = makeFile("five.txt", 5 * 1024 * 1024);
        Recorder r = new Recorder();
        long start = System.nanoTime();
        service.start(src, "five", r);
        r.await();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("[benchmark] 5 MB import took " + ms + " ms");

        assertEquals("done", r.outcome);
        byte[] original = Files.readAllBytes(src);
        assertArrayEquals(original, r.doc.getText().getBytes(StandardCharsets.ISO_8859_1));
        try (Stream<Path> files = Files.list(dir.resolve("data").resolve("docs")))
        {
            Path onDisk = files.filter(p -> p.toString().endsWith(".txt")).findFirst().orElseThrow();
            assertArrayEquals(original, Files.readAllBytes(onDisk));
        }
        assertTrue(ms < 2000, "5 MB import took " + ms + " ms (target < 2000)");
    }
}