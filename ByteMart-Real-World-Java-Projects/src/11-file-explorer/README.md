# 11 · File Explorer

> Browse your filesystem in a tree, with details on the right.

**Beginner** · about 45 minutes

A desktop file explorer: a directory tree on the left that expands lazily, and a table on the right listing the selected folder's contents with sizes and modified dates. It shows how to drive a JTree from the real filesystem and keep a JTable in sync — the two-pane pattern behind countless real applications.

## What you'll learn

- JTree lazy loading
- JTable model
- filesystem traversal
- selection events

## What it does

- Expandable directory tree
- File details table
- Sizes and modified dates
- Lazy loading on expand

## How it works

1. A JTree shows directories, loading each folder's children on expand.
2. Selecting a folder lists its files in a JTable on the right.
3. The table model exposes name, size and modified date columns.
4. A tree selection listener keeps the table in sync.

## Files in this project

- `FileExplorer.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/11-file-explorer
javac *.java
java FileExplorer
```

This opens a desktop window, so run it on a machine with a screen.

## What to expect

A window opens with the app running. Everything happens in the UI — there is no console output to watch.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The table is filled from Files.list on the folder being viewed. Why is that better than Files.walk?
2. What should the table do about a folder the user is not allowed to read?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Show a readable size and modification date for each entry.**

> Hint: Files.size and Files.getLastModifiedTime, and a formatter for both.

**2. Add rename and delete, with a confirmation before anything is removed.**

> Hint: Files.move and Files.delete; JOptionPane for the prompts.

**3. Add a search box that filters the current folder as you type.**

> Hint: Filter the model, not the disk - the listing is already in memory.

**4. Make it copy and move files, showing progress for large ones.**

> Hint: Copying a gigabyte on the event dispatch thread will freeze the window.

## Answers

**Check 1.** The table is filled from Files.list on the folder being viewed. Why is that better than Files.walk?

walk descends into every subfolder, so opening a large folder would stall while it counted files nobody asked to see. list reads one level, which is exactly what the view shows. Only fetch the data you are about to display.

**Check 2.** What should the table do about a folder the user is not allowed to read?

Say so, in the row or the status bar. The failure mode to avoid is an exception that kills the listing, or an empty table that looks like an empty folder - both leave the person with a wrong idea of what is on their disk.

**Exercise 1.** Show a readable size and modification date for each entry.

Convert bytes into KB and MB with one decimal, and format the timestamp with DateTimeFormatter. Sort the columns by the real value, not the formatted string, or 9 MB will sort after 10 KB.

**Exercise 2.** Add rename and delete, with a confirmation before anything is removed.

Refresh the table after each operation, and report failures in the status bar rather than swallowing them. Deleting a non-empty folder needs a decision - refusing is a perfectly good answer if you say why.

**Exercise 3.** Add a search box that filters the current folder as you type.

Keep the full list of entries and rebuild the table model from the ones that match. Case-insensitive matching on a substring is what people expect.

**Exercise 4.** Make it copy and move files, showing progress for large ones.

Do the transfer in a SwingWorker, publishing progress as bytes are copied, and bind it to a JProgressBar. Handle the destination already existing before you start, not halfway through.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Desktop Apps.
