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

## P2: Storage and import

**Main classes.** `FileDocumentStore` (the real `DocumentStore`: keeps a read-only copy of every document on disk and in memory), `ImportService` (imports a file on a background thread), `ImportTask` (the handle used to cancel one import) and `ImportListener` (the progress, done, cancelled and failed callbacks).

**Coupling.** `FileDocumentStore` implements P1's `DocumentStore` interface, so views and `SearchService` never see it directly; `App` picks it. `ImportService` also only knows the `DocumentStore` interface, so tests can use either store. The views (P4) call `ImportService.start()`, keep the returned `ImportTask` to cancel, and receive an `ImportListener`. P3's search calls `getAll()` once per search and works on that copy. Neither `models` nor `controllers` contains Swing code.

**Tricky pieces.**

1. **`put` writes the file outside the lock.** Writing to disk is slow, so `put` writes the document's file first with no lock held, so readers keep working. Then it takes the write lock, swaps the entry in the map and rewrites `index.tsv`. Because the swap happens under one lock, two imports of the same title can never leave two documents. Listeners are notified after the lock is released, so a listener that calls `getAll()` cannot deadlock.
2. **Writes are temp file plus rename.** Every file (documents and the index) is written as `name.tmp` and then renamed with an atomic move, so a crash never leaves a half-written file under the real name. At startup the store deletes leftover `.tmp` files, deletes document files that are not in the index, and drops index entries whose file is missing.
3. **`Document` has no id.** Files are named by a random id because titles can contain characters that are not allowed in file names, and `Alpha` and `alpha` would collide on Windows and macOS. The store keeps a private `Entry(id, document)` for each title, and the index file maps id to title. This is why `delete` takes titles, not ids.
4. **Titles are case-sensitive keys.** `Alpha` and `alpha` are two documents. `Document.BY_TITLE` ignores case, so the store adds a final tie-break on the exact title to keep the order stable. Titles are trimmed, and blank titles or titles containing tabs or line breaks are rejected, because the index file uses a tab and one line per document.
5. **Text is stored as ISO-8859-1.** This encoding maps each byte to exactly one character, so every byte comes back unchanged (downloads are byte-identical) and the text length equals the file size. That also keeps the character positions used by snippets and highlights correct.
6. **Cancel needs no cleanup.** `ImportService` reads the whole file into memory in 64 KB chunks, reporting progress and checking a `volatile` cancel flag after each chunk. It only calls `store.put()` after the last chunk, so a cancelled or failed import never touches the store or the disk. The flag is checked one last time right before `put`; a cancel that arrives after that is too late and the import finishes. Progress stops at 99% until `put` succeeds, then reports 100%, and it never goes down.
7. **Callbacks come from background threads.** `ImportListener` methods and `StoreListener.storeChanged()` are called on a worker thread, never the Swing thread. Views must use `SwingUtilities.invokeLater` before touching the screen. A listener that throws is ignored, so it cannot stop an import or skip the final callback.

## P3: Search and build scripts

_To be written by P3._

## P4: Document list, delete, import UI

_To be written by P4._

## P5: Search tabs

_To be written by P5._

## P6: Viewer and download

_To be written by P6._
