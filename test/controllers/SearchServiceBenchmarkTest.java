package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import models.Document;
import models.InMemoryDocumentStore;
import models.Query;
import models.SearchResult;
import org.junit.jupiter.api.Test;

/**
 * Checks the performance targets from the design doc (goals.md / uc2-search.md) and prints the
 * measured times as "[benchmark]" lines.
 */
class SearchServiceBenchmarkTest {

    private static final Query QUERY = new Query("computer algorithm");

    /** Random lowercase letters and spaces, the same every run. */
    private static char[] filler(Random random, int size) {
        char[] text = new char[size];
        for (int i = 0; i < size; i++) {
            int r = random.nextInt(27);
            text[i] = r == 26 ? ' ' : (char) ('a' + r);
        }
        return text;
    }

    private static long millisSince(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    /** Target: search 100 documents of 1 MB each in under 1 second. */
    @Test
    void searching100OneMegabyteDocumentsTakesUnder1Second() {
        InMemoryDocumentStore store = new InMemoryDocumentStore();
        Random random = new Random(42);
        for (int i = 0; i < 100; i++) {
            char[] text = filler(random, 1_000_000);
            if (i % 10 == 0) {
                "Computer Algorithm".getChars(0, 18, text, 900_000);
            }
            store.put(String.format("doc-%03d", i), new String(text));
        }
        SearchService parallel = new SearchService(store);
        SearchService single = new SearchService(store, 1);
        try {
            parallel.search(QUERY); // warm up the JIT
            single.search(QUERY);

            long start = System.nanoTime();
            List<SearchResult> results = parallel.search(QUERY);
            long ms = millisSince(start);

            start = System.nanoTime();
            single.search(QUERY);
            long singleMs = millisSince(start);

            System.out.println("[benchmark] search 100 x 1 MB: " + ms + " ms with "
                    + Runtime.getRuntime().availableProcessors() + " threads, "
                    + singleMs + " ms with 1 thread");
            assertEquals(10, results.size());
            assertTrue(ms < 1_000, ms + " ms (target < 1000)");
        } finally {
            parallel.shutdown();
            single.shutdown();
        }
    }

    /** Target: find every match in a 5 MB document (for highlighting) in under 1 second. */
    @Test
    void findingAllMatchesIn5MegabyteDocumentTakesUnder1Second() {
        char[] text = filler(new Random(7), 5_000_000);
        for (int at = 0; at < text.length; at += 10_000) {
            "computer algorithm".getChars(0, 18, text, at);
        }
        Document doc = new Document("big", new String(text));
        PhraseMatcher.findAll(doc, QUERY); // warm up the JIT

        long start = System.nanoTime();
        int[] matches = PhraseMatcher.findAll(doc, QUERY);
        long ms = millisSince(start);

        System.out.println("[benchmark] findAll in 5 MB: " + ms + " ms (" + matches.length + " matches)");
        assertEquals(500, matches.length);
        assertTrue(ms < 1_000, ms + " ms (target < 1000)");
    }
}
