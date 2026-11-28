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

_To be written by P3._

## P4: Document list, delete, import UI

_To be written by P4._

## P5: Search tabs

_To be written by P5._

## P6: Viewer and download

_To be written by P6._
