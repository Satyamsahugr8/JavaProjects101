# 07 · Expense Tracker

> Track spending, persist to CSV, and get a budget report.

**Beginner** · about 40 minutes

A personal expense tracker that records spending, saves it to a CSV file you can open in any spreadsheet, and reports a monthly total, a per-category breakdown and a budget warning. It is a complete little finance tool, and a clean example of modelling records, persisting them and turning raw rows into a useful summary.

### The mistake this avoids: Keeping the only copy in memory

The tracker writes to a file and reads it back rather than holding everything in a list that dies with the process. It is the smallest possible version of persistence, and the exercises below quickly show where a hand-rolled CSV stops being enough - which is the argument for the databases in projects 13-18.

## What you'll learn

- record modelling
- CSV persistence
- stream grouping
- date handling

## What it does

- Records dated expenses
- Saves and loads CSV
- Per-category breakdown
- Monthly total and budget alert

## How it works

1. Model an expense as a record: date, category, amount, note.
2. Write them out as CSV rows and read them straight back.
3. Group by category and sum with a stream to build the breakdown.
4. Compare the month's total against a budget and warn if it is over.

## Files in this project

- `ExpenseTracker.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/07-expense-tracker
javac *.java
java ExpenseTracker
```

That runs a self-contained demo with sample data.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The CSV is split on commas. What happens to an expense described as 'Dinner, then a movie'?
2. Amounts are stored as double. Add 0.10 and 0.20 in Java and print the result - why does that matter here?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Store amounts as whole paise in a long, and format them for display.**

> Hint: Multiply on the way in, divide only when printing.

**2. Quote fields that contain a comma when writing, and read them back correctly.**

> Hint: Wrap the field in double quotes, and double any quote inside it.

**3. Add a monthly report: totals per month, not just per category.**

> Hint: LocalDate can give you a YearMonth.

**4. Give each category its own budget and warn when one is exceeded.**

> Hint: A second file, or a header section in the same one.

## Answers

**Check 1.** The CSV is split on commas. What happens to an expense described as 'Dinner, then a movie'?

The line splits into more fields than expected, and the values shift into the wrong columns or the parse fails outright. Real CSV requires quoting and escaping rules, which is exactly why people reach for a library instead of split(",").

**Check 2.** Amounts are stored as double. Add 0.10 and 0.20 in Java and print the result - why does that matter here?

You get 0.30000000000000004, because binary floating point cannot represent those values exactly. Over hundreds of expenses the error accumulates and a total is off by a rupee, with no way to explain where it went. Money belongs in BigDecimal, or in an integer count of paise.

**Exercise 1.** Store amounts as whole paise in a long, and format them for display.

Change the field to long, parse rupees into paise on input, and divide by 100 with two decimal places when printing. The totals become exact, and the only place decimals exist is the display.

**Exercise 2.** Quote fields that contain a comma when writing, and read them back correctly.

Write the quoting in toCsv() and the matching parse in fromCsv(). Test with a description containing a comma, a quote and both together - the third case is the one hand-written parsers usually get wrong.

**Exercise 3.** Add a monthly report: totals per month, not just per category.

Group by YearMonth in a TreeMap so the months come out in order, and print a total per month with the categories underneath. Sorting by value inside each month makes the report immediately useful.

**Exercise 4.** Give each category its own budget and warn when one is exceeded.

Load budgets into a map, compare against byCategory(), and mark the ones over the limit. Decide what an unbudgeted category should do - counting it and saying it has no budget is friendlier than ignoring it.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Data & Text Tools.
