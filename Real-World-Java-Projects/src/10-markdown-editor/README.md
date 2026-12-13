# 10 · Markdown Editor

> Type Markdown on the left, see live HTML on the right.

**Intermediate** · about 50 minutes · worth doing first: project 09

A desktop Markdown editor with a live preview: a split window where you type Markdown on the left and see it rendered as HTML on the right, updating as you type. It brings together Swing's document listeners, a JEditorPane rendering HTML, and the same conversion logic as the command-line converter — a real, useful tool you would actually reach for.

### The mistake this avoids: Touching the interface from the wrong thread

Swing is single-threaded: every component must be created and changed on the event dispatch thread. That is what the SwingUtilities.invokeLater around the window start is for. Break the rule and you get a UI that works on your machine and freezes or paints garbage on someone else's - a bug that is miserable to reproduce.

## What you'll learn

- JSplitPane
- DocumentListener
- JEditorPane HTML
- live rendering

## What it does

- Split editor and preview
- Renders as you type
- Headings, bold, italic, lists
- Load and save files

## How it works

1. A JSplitPane holds a text editor and an HTML preview pane.
2. A DocumentListener fires on every keystroke in the editor.
3. Each change re-runs the Markdown conversion and updates the preview.
4. A JEditorPane set to text/html renders the resulting HTML.

## Files in this project

- `MarkdownEditor.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/10-markdown-editor
javac *.java
java MarkdownEditor
```

This opens a desktop window, so run it on a machine with a screen.

## What to expect

A window opens with the app running. Everything happens in the UI — there is no console output to watch.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The preview updates through a DocumentListener. Why not just refresh it on every key press?
2. What would go wrong if the file were saved directly inside the listener, on every change?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Show the file name and an asterisk in the title bar when there are unsaved changes.**

> Hint: The DocumentListener already knows when the text changed.

**2. Export the preview as a standalone HTML file.**

> Hint: Project 09 already produces a full page with a stylesheet.

**3. Add find and replace across the document.**

> Hint: JTextArea gives you the text; the tricky part is the interface, not the search.

**4. Move the conversion off the event dispatch thread for large documents.**

> Hint: SwingWorker exists exactly for this.

## Answers

**Check 1.** The preview updates through a DocumentListener. Why not just refresh it on every key press?

A key listener misses everything that is not typing - paste, undo, programmatic changes, drag and drop. The document is the actual source of truth, so listening to it catches every edit no matter how it arrived.

**Check 2.** What would go wrong if the file were saved directly inside the listener, on every change?

Every keystroke would write to disk on the event dispatch thread, so the editor would stutter on a large document and could leave a half-written file if it died mid-save. Saving belongs on an explicit action, and long work belongs off the EDT.

**Exercise 1.** Show the file name and an asterisk in the title bar when there are unsaved changes.

Track a dirty flag, set it on change, clear it on save, and rebuild the title from the file name plus the flag. Then use it to warn before closing.

**Exercise 2.** Export the preview as a standalone HTML file.

Reuse the same document wrapper, ask for a destination with a JFileChooser, and write it out. Reusing the converter rather than copying it is the point of the exercise.

**Exercise 3.** Add find and replace across the document.

A small dialog with two fields and buttons for next and replace all. Highlight the match and scroll to it, and decide what 'replace all' does to the undo history before you write it.

**Exercise 4.** Move the conversion off the event dispatch thread for large documents.

Convert in doInBackground and apply the result in done(). Then handle the case where the user keeps typing while a conversion is running - cancelling the previous worker is usually right.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Desktop Apps.
