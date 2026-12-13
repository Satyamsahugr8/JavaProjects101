# 06 · Duplicate File Finder

> Finds identical files by reading as few of them as possible.

**Beginner** · about 45 minutes

A command-line tool that finds files with identical contents anywhere under a folder, and can clear the extra copies out. The interesting part is what it does not do: files are grouped by size first, and only files that share a size with something else are ever opened, because a file with a unique size cannot possibly have a twin. On a real folder that means most files are never read at all, which is the difference between a tool you use and a script you abandon.

### The mistake this avoids: Hashing every file it finds

The obvious version reads and hashes everything, which makes the tool unusable on a real photo folder. Grouping by size first costs nothing - the size comes from the directory entry, not from opening the file - and files with a unique size cannot possibly have a twin. Most files are then never opened at all.

## What you'll learn

- SHA-256 hashing in chunks
- cheap-check-before-expensive-check
- walking a file tree
- safe destructive operations with --dry-run

## What it does

- scans any folder and groups files that are byte-for-byte identical
- groups by size first, so most files are never opened
- reports how many files were seen against how many were actually read
- --dry-run shows what would be deleted; --delete does it
- --min-size skips the small files that clutter every report

## How it works

1. Walk the folder and record every file's size.
2. Throw away every size that only one file has - those cannot be duplicates.
3. Hash only what is left, reading each file in 64 KB chunks.
4. Group by hash, sort by wasted space, and optionally remove the extra copies.

## Files in this project

- `DuplicateFinder.java` — the scanning engine and the command-line interface around it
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
cd src/06-duplicate-file-finder
javac *.java
java DuplicateFinder
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java DuplicateFinder ~/Downloads
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why is grouping by size before hashing correct? Could two identical files ever have different sizes?
2. The tool keeps the first file in each group. Why is 'first' a poor rule for a real tool?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add --extensions jpg,png so only certain file types are scanned.**

> Hint: Filter the walk before anything is grouped, and compare in lower case.

**2. Choose the keeper by a rule instead of by walk order: the shortest path, or the oldest file.**

> Hint: Files.getLastModifiedTime gives you the timestamp.

**3. Show progress while scanning a folder with tens of thousands of files.**

> Hint: Report on the hashing pass, since that is the slow one.

**4. Add a third stage: compare the first 4 KB before hashing the whole file.**

> Hint: Same principle as the size check - cheap test first, expensive test only for survivors.

## Answers

**Check 1.** Why is grouping by size before hashing correct? Could two identical files ever have different sizes?

No - identical content means identical length, so the shortcut can never miss a duplicate. That is what makes it a safe optimisation rather than a guess: it removes candidates that are provably impossible, not merely unlikely.

**Check 2.** The tool keeps the first file in each group. Why is 'first' a poor rule for a real tool?

The order comes from the directory walk, which is arbitrary and can change between runs. A person expects to keep the original, or the copy in the tidiest folder. A tool that deletes files should decide by a rule it can explain, not by luck.

**Exercise 1.** Add --extensions jpg,png so only certain file types are scanned.

Split the option on commas into a set, pull the extension off each file name, and skip anything that does not match. Files with no extension need a decision - excluding them is fine, as long as --help says so.

**Exercise 2.** Choose the keeper by a rule instead of by walk order: the shortest path, or the oldest file.

Sort each group before reporting, by path length or by modification time, and make the rule an option. Print which rule was used, so a person deleting files can see why that copy was spared.

**Exercise 3.** Show progress while scanning a folder with tens of thousands of files.

Count files as they are hashed and print a running count to stderr, overwriting the line with a carriage return. Keep stdout clean so the report can still be piped somewhere.

**Exercise 4.** Add a third stage: compare the first 4 KB before hashing the whole file.

Within each size group, group by the hash of the first 4 KB, then fully hash only groups that still have more than one member. Measure it on a big folder; if the files differ early, this is a large win, and if they do not, it costs one extra read.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Security & Files.
