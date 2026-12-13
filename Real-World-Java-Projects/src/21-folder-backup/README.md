# 21 · Folder Backup Tool

> Zip a folder, inspect the archive, restore it - with the classic zip attack blocked.

**Intermediate** · about 55 minutes · worth doing first: project 06

A three-command backup tool: back a folder up into a timestamped zip, list what is inside an archive, and restore it somewhere. The restore path is the interesting one. A zip entry can claim a name like ../../etc/passwd, and a naive restore will write exactly there - it is a real vulnerability with a name, zip slip. Here every entry is resolved and checked against the target folder before a byte is written, and existing files are protected unless you ask for them to be replaced.

### The mistake this avoids: Trusting the names inside an archive

A zip entry can be called ../../../etc/passwd, and a restore that resolves it against the target folder will write exactly there. The attack has a name - zip slip - and it has shipped in a great many real tools. Every entry here is resolved, normalised and checked against the target before a single byte is written.

## What you'll learn

- reading and writing zip archives
- the zip slip path traversal attack
- glob matching with PathMatcher
- safe defaults for destructive operations

## What it does

- backup, list and restore, each as its own command
- --exclude with glob patterns to leave build output behind
- restore refuses any entry that resolves outside the target folder
- existing files are never replaced unless --overwrite is passed
- compression ratio and file counts reported after every run

## How it works

1. Backup walks the folder, skips anything matching the exclude glob, and streams each file into the zip.
2. List reads the archive's entries without extracting anything.
3. Restore resolves each entry against the target and rejects any path that escapes it.
4. Files already present are left alone unless --overwrite says otherwise.

## Files in this project

- `FolderBackup.java` — the archiving engine and the command-line interface around it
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
cd src/21-folder-backup
javac *.java
java FolderBackup
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java FolderBackup backup ./project
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why does listing an archive use ZipFile while restoring uses ZipInputStream?
2. The check is target.normalize().startsWith(root). What does normalize() do that makes it work?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Skip files that have not changed since the last backup.**

> Hint: Compare modification times against the entries in the previous archive.

**2. Verify an archive: check every entry can be read and its CRC matches.**

> Hint: The zip format already stores a checksum per entry.

**3. Add --exclude more than once, so several patterns can be given.**

> Hint: The parser currently keeps the last value for a repeated option.

**4. Write a test that proves the zip slip guard holds.**

> Hint: You will need to build a malicious archive on purpose.

## Answers

**Check 1.** Why does listing an archive use ZipFile while restoring uses ZipInputStream?

The uncompressed sizes live in the central directory at the end of the file, and only ZipFile reads it. Streaming through the entries would report every size as unknown. Restoring does not need the sizes, so a stream is the cheaper choice there.

**Check 2.** The check is target.normalize().startsWith(root). What does normalize() do that makes it work?

It collapses the .. segments, so the path becomes the place it actually points to before anything is compared. Without it, a path that walks out and back in still looks like a string beginning with the root, and the check passes when it should not.

**Exercise 1.** Skip files that have not changed since the last backup.

Read the old archive's entry times, include only newer files, and record what was skipped. Then work out what happens to a file that was deleted - which is where incremental backup gets genuinely hard.

**Exercise 2.** Verify an archive: check every entry can be read and its CRC matches.

Read each entry fully and compare the computed CRC with the stored one, reporting any mismatch and exiting non-zero. A backup you have never verified is a hope, not a backup.

**Exercise 3.** Add --exclude more than once, so several patterns can be given.

Collect the values into a list and match against all of them. Decide whether patterns match the file name or the whole relative path, document it in --help, and be consistent.

**Exercise 4.** Write a test that proves the zip slip guard holds.

Create an archive containing an entry named with several ../ segments, restore it into a temporary folder, and assert that the restore fails and no file appears outside the target. Then remove the guard and watch the test fail.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — APIs, Media & Dev Tools.
