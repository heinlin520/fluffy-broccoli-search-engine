# Local Search Engine: Design Document

A Java Swing app that imports plain-text documents and searches them by exact phrase,
ignoring case. It has one frame: the document list on the left and one tab per search on the
right. Slow work runs on background threads so the GUI never freezes.

The code follows MVC: `models` (data), `controllers` (logic, no Swing code, tested with JUnit)
and `views` (Swing). `app.App` creates the store and the frame. Views hear about store changes
through `StoreListener` (Observer pattern).

## Contents

| Section | File | Owner |
|---|---|---|
| Goals and Non goals | [goals.md](goals.md) | P2 |
| Class diagram | [class-diagram.md](class-diagram.md) | P1 |
| Use case #1: import | [uc1-import.md](uc1-import.md) | P2 |
| Use case #2: search | [uc2-search.md](uc2-search.md) | P3 |
| Use case #3: manage | [uc3-manage.md](uc3-manage.md) | P4 |
| Use case #4: read | [uc4-read.md](uc4-read.md) | P6 |
| Use case #5: download | [uc5-download.md](uc5-download.md) | P6 |
| Multithreading | [threading.md](threading.md) | P5 |
| Implementation | [implementation.md](implementation.md) | Everyone |
| Timeline and Responsibility | [timeline.md](timeline.md) | P1 |
| Adjustment (Nov 9) | [adjustment.md](adjustment.md) | P5 |

## Architecture decision (P1)

**Chosen: MVC packages, views observe the store.** Controllers have no Swing code, so they can
be tested without clicking buttons. The store tells every interested view when documents
change, so a view doesn't need to know who changed them.

**Alternatives considered:**

- *Views poll the store on a timer.* Simpler, but wastes work and the list lags behind.
- *One class with no layers.* Quick to start, but everyone edits the same file, logic can only
  be tested through the GUI, and it breaks the MVC requirement.
