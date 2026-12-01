# Implementation

Each person writes their own section: main classes, how they connect to other code, and
anything tricky.

## P1: Models, main frame, app

**Main classes.** `Document` (title, text, lowercase text), `Query` (search phrase),
`SearchResult` (document, first match index, snippet), the `DocumentStore` interface with
`InMemoryDocumentStore`, `StoreListener`, `MainFrame` and `App`.

**Coupling.** Every package uses the model classes, so changes to them must be agreed by the
group. Views only use the `DocumentStore` interface; `App` picks the implementation, so
switching to P2's `FileDocumentStore` is a one-line change.

**Tricky pieces.**

1. **Lowercase text keeps the same length.** `String.toLowerCase()` can change a string's
   length (`"İ"` becomes two characters), which would shift snippet and highlight positions.
   `Document` lowercases one character at a time instead.
2. **Listeners can run on a background thread.** An import finishes on a worker thread, so
   the store calls listeners there. Swing is not thread-safe, so `DocumentListPanel` wraps
   its update in `SwingUtilities.invokeLater`. Every view listener must do the same.
3. **`getAll()` returns a copy.** A search can loop over it while other threads import or
   delete documents.

## P2: Storage and import

_To be written by P2._

## P3: Search and build scripts

**Main classes.**

```java
public final class PhraseMatcher {
    public static int firstMatch(Document doc, Query query);  // -1 if none
    public static int[] findAll(Document doc, Query query);   // ascending, non-overlapping
}
public final class SnippetBuilder {
    public static final int CONTEXT = 40;
    public static String build(String text, int matchStart, int matchLength);
}
public class SearchService {
    public SearchService(DocumentStore store);                // one thread per core
    public SearchService(DocumentStore store, int threads);
    public List<SearchResult> search(Query query);
    public List<SearchResult> search(Query query, IntConsumer progress, BooleanSupplier cancelled);
    public void shutdown();
}
```

**Coupling.** Matching relies on `Document.getLowerText()` and `Query.getLowerPhrase()` being
lowercased the same way and having the same length as the original text. If either changes, the
snippet and highlight positions break. P5's search tab calls
`search(query, progress, cancelled)` from a `SwingWorker`, and P6's viewer uses
`PhraseMatcher.findAll` for the highlights and "x of n". `SearchService` only depends on the
`DocumentStore` interface, so it works with both the in-memory and the file store.
**Ownership:** `App` should create **one** `SearchService` and pass it to the search tabs. Each
instance owns a thread pool that lives until `shutdown()`, so creating one per tab would leave
idle threads behind for every tab ever opened. Several tabs can search on the shared instance at
the same time.

**Tricky pieces.**

1. **Progress comes from the caller's thread, not the pool.** The calling thread waits on an
   `ExecutorCompletionService` with a 50 ms timeout. When a document finishes it reports progress
   if the whole percent went up (so at most 101 reports, however many documents), and on every
   wake-up it checks `cancelled`. The UI therefore never gets callbacks
   from several threads at once, and a Cancel is noticed within about 50 ms even while documents
   are still being matched.
2. **Order does not depend on thread timing.** Each task writes into its own slot of a
   `SearchResult[]` indexed by title order. `Future.get()` on each finished task also guarantees
   the caller sees that write (happens-before), so the array needs no locking.
3. **Two ways to cancel.** `cancelled` returning true, or an interrupt (what
   `SwingWorker.cancel(true)` does when a tab is closed), both stop the remaining tasks and throw
   `CancellationException`. On an interrupt the thread's interrupt flag is set again, so the
   caller can still see it.
4. **Build scripts on Windows and macOS.** Java on Windows separates classpath entries with `;`,
   macOS/Linux with `:`. `build/env.sh` picks the right one from `uname -s`. Source files are passed
   to `javac` through a file (`@out/main-sources.txt`) to avoid Windows command-line length limits.

## P4: Document list, delete, import UI

_To be written by P4._

## P5: Search tabs

_To be written by P5._

## P6: Viewer and download

_To be written by P6._
