# 08 · Web Log Analyzer

> Streams an access log of any size and answers the questions you actually ask of it.

**Intermediate** · about 45 minutes

A command-line report over a web server access log: how much traffic, what proportion failed, the busiest pages, the busiest clients and the busiest hours. The file is streamed line by line rather than loaded, so log size stops being a concern, and lines that do not match the expected format are counted rather than silently dropped. With --fail-over it returns a failing exit code when the error rate crosses a threshold, which turns it into a deployment check.

### The mistake this avoids: Reading the whole log into a list

readAllLines is fine until someone points the tool at a real access log, which is measured in gigabytes. Files.lines hands over one line at a time, so memory use stays flat whatever the file size. The try-with-resources around it matters just as much: the stream holds an open file handle.

## What you'll learn

- regular expressions with capture groups
- streaming a file with Files.lines
- counting with Map.merge and sorting by value
- writing JSON by hand

## What it does

- traffic, error rate, bytes served and status class breakdown
- rankings for busiest paths, clients and hours, with --top to size them
- --json for a machine-readable summary, written without a library
- --fail-over turns the tool into a pass/fail check for scripts
- malformed lines are reported as a count, not quietly ignored

## How it works

1. One regular expression pulls the client, timestamp, method, path, status and size out of each line.
2. The file is read as a stream, so memory use does not grow with the log.
3. Counts are gathered into maps with merge(), then sorted by value for the rankings.
4. The report is printed for humans, or as hand-written JSON for other tools.

## Files in this project

- `LogAnalyzer.java` — the parsing and reporting engine plus the command-line interface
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
cd src/08-web-log-analyzer
javac *.java
java LogAnalyzer
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java LogAnalyzer access.log --top 10
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. What leaks if the Files.lines stream is not closed?
2. The pattern matches the client with \S+ rather than a strict IP address pattern. Why is the loose version the better choice?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add --since and --until to report on a window of time.**

> Hint: The timestamp is already captured; parse it with DateTimeFormatter.

**2. Report bytes served per path, alongside the request counts.**

> Hint: The size is already parsed for the running total.

**3. Find the busiest single minute, not just the busiest hour.**

> Hint: hourOf() already slices the timestamp; a minute needs a little more of it.

**4. Support the combined log format, which adds a referrer and a user agent.**

> Hint: Both are quoted strings at the end of the line.

## Answers

**Check 1.** What leaks if the Files.lines stream is not closed?

An operating system file handle, every time. The limit is usually a few thousand, so a short program gets away with it and a long-running one eventually cannot open anything at all - a failure that appears far away from the code that caused it.

**Check 2.** The pattern matches the client with \S+ rather than a strict IP address pattern. Why is the loose version the better choice?

Access logs carry hostnames, IPv6 addresses and plain '-' for unknown clients. A strict IPv4 pattern would push all of those into the malformed bucket and quietly understate your traffic. Being permissive where the format genuinely varies keeps the counts honest.

**Exercise 1.** Add --since and --until to report on a window of time.

Parse the log timestamp into a ZonedDateTime once per line and skip lines outside the range. Parsing dates is far slower than matching the regex, so only do it when a window was actually requested.

**Exercise 2.** Report bytes served per path, alongside the request counts.

Add a second map keyed by path accumulating bytes, and print it beside the counts. The interesting result is usually a path with few requests and an enormous share of the bandwidth.

**Exercise 3.** Find the busiest single minute, not just the busiest hour.

Key the map by hour and minute together, then take the maximum. This is how you spot a burst that an hourly average completely hides.

**Exercise 4.** Support the combined log format, which adds a referrer and a user agent.

Extend the pattern with two more quoted groups, and make the extra groups optional so both formats still parse. Then add a ranking of user agents, and watch how much of your traffic turns out to be bots.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Data & Text Tools.
