# 22 · File Diff Tool

> A real diff: longest common subsequence, unified output, and the right exit codes.

**Intermediate** · about 60 minutes

Compares two text files and prints what changed in the same unified format git and patch use, hunks and all. Underneath it is a longest-common-subsequence walk: the lines the two files share, in order, are the ones left alone, and everything else is an insertion or a deletion. It follows the diff convention of returning 0 when the files match and 1 when they do not, so it drops straight into a shell script or a build check.

### The mistake this avoids: Comparing line by line

Walking both files together and reporting every line where they differ produces a useless diff: insert one line at the top and every remaining line is reported as changed. Finding the longest common subsequence first identifies which lines survived, so the report shows the edit a person actually made.

## What you'll learn

- longest common subsequence with dynamic programming
- unified diff format and hunks
- exit codes as a contract
- reconstructing an answer from a DP table

## What it does

- unified diff output with configurable context lines
- side-by-side two-column layout as an alternative
- --ignore-space for whitespace-only changes
- --brief to only report whether the files differ
- exit code 0 when identical and 1 when not, exactly like diff

## How it works

1. Fill a DP table with the length of the longest common subsequence from each position.
2. Walk the table from the start, choosing to keep, delete or insert at each step.
3. Collect the changed lines into hunks, padded with context on both sides.
4. Print the hunks with @@ headers, or lay the same edits out in two columns.

## Files in this project

- `FileDiff.java` — the comparison engine and the command-line interface around it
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
cd src/22-file-diff
javac *.java
java FileDiff
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java FileDiff old.java new.java
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The table is filled from the bottom right corner backwards, then walked from the top left forwards. Why the two directions?
2. What is the cost of this algorithm on two files of ten thousand lines, and what would you do about it?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Trim the matching lines at the start and end before building the table.**

> Hint: Two files that differ in the middle share a long identical head and tail.

**2. Add colour to the output when it is going to a terminal.**

> Hint: ANSI escape codes, but only when stdout is not being redirected.

**3. Show what changed within a line, not just that the line changed.**

> Hint: The same algorithm, applied to words instead of lines.

**4. Read one side from standard input so the tool can be used in a pipe.**

> Hint: A single dash conventionally means standard input.

## Answers

**Check 1.** The table is filled from the bottom right corner backwards, then walked from the top left forwards. Why the two directions?

Each cell needs the answers for the smaller problems to its right and below, so filling has to start at the end. Once every cell knows the best it can do, walking forward and always taking the better neighbour reconstructs one optimal path.

**Check 2.** What is the cost of this algorithm on two files of ten thousand lines, and what would you do about it?

The table is lines times lines, so a hundred million cells - hundreds of megabytes and noticeably slow. Real diff tools trim the identical head and tail first and use an algorithm proportional to the size of the difference rather than the files.

**Exercise 1.** Trim the matching lines at the start and end before building the table.

Count the shared prefix and suffix, run the comparison on the middle only, and offset the line numbers when reporting. Measure the improvement on two nearly identical large files.

**Exercise 2.** Add colour to the output when it is going to a terminal.

Check System.console() to decide, and add a --no-color option for when the guess is wrong. Colour in a redirected file turns into unreadable escape sequences, which is why the check comes first.

**Exercise 3.** Show what changed within a line, not just that the line changed.

Pair each removed line with the added line that replaced it, split both into words, and diff those. Deciding which lines to pair is the interesting part - similarity above a threshold is a reasonable rule.

**Exercise 4.** Read one side from standard input so the tool can be used in a pipe.

Accept - as a file name and read System.in for that side. Now the tool composes with everything else, which is the whole reason the pack's tools write to stdout by default.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — APIs, Media & Dev Tools.
