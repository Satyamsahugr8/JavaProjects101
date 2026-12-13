# 09 · Markdown to HTML

> A Markdown converter that writes a finished, styled page - or pipes a fragment.

**Beginner** · about 40 minutes

Turns a Markdown file into HTML: headings, paragraphs, bullet and numbered lists, block quotes, rules, fenced code blocks and inline bold, italic, code and links. It writes a complete styled page by default, picking the title up from the first heading, and can emit just the converted body instead for pasting into a template. Output goes to stdout unless a file is named, so it composes with everything else on the command line.

### The mistake this avoids: Escaping at the wrong moment

inline() escapes the text first and only then adds the tags it means to produce. Escape afterwards and you mangle your own markup into &lt;strong&gt;. Never escape and a document containing a script tag runs in whoever opens the page. Escape what came in, then add what you control - in that order, every time.

## What you'll learn

- a line-driven state machine
- regular expression replacement for inline formatting
- HTML escaping and why it comes first
- stdout as the default output

## What it does

- headings, lists (bulleted and numbered), quotes, rules and code blocks
- inline bold, italic, code and links
- a complete HTML page with a readable built-in stylesheet
- --fragment for just the body, --css to bring your own styles
- writes to stdout by default so it can be piped into other tools

## How it works

1. Each line is classified in turn - the converter is a state machine, not a parser.
2. Open lists and code blocks are tracked so they can be closed at the right moment.
3. Text is escaped first, then inline patterns are applied, so markup cannot inject HTML.
4. The body is wrapped in a page with a title taken from the first heading.

## Files in this project

- `MarkdownToHtml.java` — the converter and the command-line interface around it
- `Cli.java` — the small shared argument parser: flags, options and positional arguments
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/09-markdown-to-html
javac *.java
java MarkdownToHtml
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java MarkdownToHtml README.md
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. What breaks if the escaping happens after the bold and italic patterns are applied?
2. This is a state machine over lines, not a parser. What can it never handle?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Support nested lists by counting the spaces before the bullet.**

> Hint: The current code tracks one open list; nesting needs a stack of them.

**2. Give every heading an id, and build a table of contents from them.**

> Hint: Lower-case the text and replace anything that is not a letter or digit with a dash.

**3. Add tables: a header row, a dashed separator, and body rows split on pipes.**

> Hint: Three line shapes to recognise, and a new state to track.

**4. Carry the language on a fenced code block through to the HTML.**

> Hint: ```java already parses - the word after the backticks is being thrown away.

## Answers

**Check 1.** What breaks if the escaping happens after the bold and italic patterns are applied?

The tags the converter just created get escaped too, so the reader sees the literal text <strong>bold</strong> instead of bold text. The input and the markup have to be treated differently, which is only possible if you escape before you generate.

**Check 2.** This is a state machine over lines, not a parser. What can it never handle?

Anything nested: a list inside a list, a quote containing a code block, emphasis spanning several lines. Those need a tree of nodes rather than a few boolean flags, which is the line where a real Markdown library starts.

**Exercise 1.** Support nested lists by counting the spaces before the bullet.

Measure the indent, push a new list when it grows and close lists when it shrinks. Keep the open tags on a Deque so several can be closed at once when the indent drops back to zero.

**Exercise 2.** Give every heading an id, and build a table of contents from them.

Emit <h2 id="what-we-ship">, collect the pairs while converting, and render the list of links before the body. Watch for two headings with the same text - appending a counter is the usual fix.

**Exercise 3.** Add tables: a header row, a dashed separator, and body rows split on pipes.

Detect the separator row to confirm it really is a table, then emit thead and tbody. Handle a row with the wrong number of cells rather than letting it produce broken HTML.

**Exercise 4.** Carry the language on a fenced code block through to the HTML.

Read the rest of the fence line and emit <code class="language-java">. Escape it like any other input: a language of "><script>" must not become part of the markup.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Data & Text Tools.
