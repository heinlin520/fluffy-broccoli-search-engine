# Document List and Import: P4 Overview

## Purpose
This is the left half of the application. It displays every imported document, lets the user delete documents, and shows the progress of files that are being imported.

## What the user can do
- **View all documents**, sorted by title. Each one shows a preview of its first 500 characters.
- **Import a file** by choosing it, confirming or editing its title, and watching a progress bar while it loads.
- **Cancel an import** using the small **x** button beside its progress bar.
- **Delete documents** by checking the box next to each one and clicking Delete. A confirmation dialog then lists every selected title before anything is removed.

## Key goal
**The window never freezes.** Importing and deleting run in the background, so the user can keep using the application while they work.

## Components
Built with MVC.

| Component | Purpose |
|---|---|
| Document table | Displays each document's title, a preview of its text, and a checkbox for deletion |
| Delete confirmation dialog | Shows the titles of the selected documents in a scrollable list so the user can confirm the deletion |
| Progress rows | Show one row per running import, containing the title, a progress bar, and a cancel button |
| Import tracker | Keeps a record of which imports are running and how much of each is complete |
| Import flow | Controls the order of the import steps: choose a file, choose a title, and confirm a replacement if the title already exists |

## Design choices

| Question | Chosen | Alternative |
|---|---|---|
| How to display documents | A table | A list with a checkbox in each item |
| Delete confirmation | The standard Swing dialog | A custom-built dialog |
| Where progress is shown | A separate panel below the table | Progress bars inside the table |

**Reasons:**
- **Table:** The requirements call for columns, and Swing's table already displays columns and automatically shows a checkbox for any true/false column. A list would need custom code to do both.
- **Standard dialog:** It already provides the buttons, the warning icon, and keyboard support, so a custom dialog would add code without adding anything the user can see.
- **Separate progress panel:** Putting a clickable cancel button inside a table cell requires significant custom code. An importing file also has no row in the table yet, because it has not been stored.

## Behavior to be aware of
- **Cancelling is not instant.** The cancel button asks the import to stop, and the progress row disappears once the import confirms that it has stopped. If the request arrives too late, the document is still saved.
- **One import per title at a time.** Starting an import with a title that is already importing is refused, and the user sees a message explaining why.
- **Re-importing an existing title** asks the user whether to replace the stored document.
- **Progress bar placement.** The bars appear below the table instead of beside each document.