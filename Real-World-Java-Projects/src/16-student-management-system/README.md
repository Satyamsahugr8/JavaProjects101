# 16 · Student Management System

> Students, syllabus and results - with a credit-weighted GPA the database helps compute.

**Advanced** · about 80 minutes · worth doing first: project 13

A complete academic records application. Students, courses and enrolments live in an embedded SQL database, and the Swing interface covers the roll, the syllabus, and a marks desk. Grades are never typed in by hand: you enter marks, the service applies the marking scale, and the GPA is weighted by each course's credits so a four-credit paper counts twice as much as a two-credit one. A UNIQUE constraint on the enrolment table makes a duplicate enrolment impossible even if the code above it were wrong.

### The mistake this avoids: Reading a NULL as a zero

getInt on a NULL column returns 0 with no complaint, so a student who has not sat the exam yet quietly becomes a student who scored zero, and the class average is wrong. wasNull() is the only way to tell the two apart, and it has to be asked immediately after the read.

## What you'll learn

- composite UNIQUE constraints
- nullable columns and wasNull()
- weighted averages over joined tables
- layered architecture with transactions

## What it does

- Swing UI: overview, students, courses and enrolments tabs
- Admission plus first-term enrolments written as one transaction
- Duplicate enrolment blocked by both the service and the schema
- Marks validated, grades derived, GPA weighted by credits
- Report cards, class ranking, subject averages and grade spread

## How it works

1. Db builds the schema, including the UNIQUE pair that stops double enrolment.
2. EnrollmentDao keeps marks nullable and reads them back with wasNull().
3. CollegeService applies the marking scale and computes the credit-weighted GPA.
4. The Swing panels call the service, so no screen writes SQL of its own.

## Files in this project

- `Db.java` — database layer - connection settings, schema creation and the opening roll
- `Course.java` — model - one subject on the syllabus, as a Java record
- `Student.java` — model - one student on the roll, as a Java record
- `Enrollment.java` — model - a student sitting a course, plus the marking scale and grade points
- `CourseDao.java` — data access - course SQL and the per-subject average query
- `StudentDao.java` — data access - student SQL and a transaction-aware insert
- `EnrollmentDao.java` — data access - enrolments, marks, ranking and grade distribution
- `CollegeService.java` — service layer - academic rules, GPA calculation and the admission transaction
- `CollegeApp.java` — entry point - opens the UI, or runs the headless self-test
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI - the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI - class ranking, subject averages and grade counts
- `StudentsPanel.java` — UI - the roll, with search and a printable report card
- `CoursesPanel.java` — UI - manage the syllabus and its credit weights
- `EnrollmentsPanel.java` — UI - enrol students and enter marks
- `run.sh` — one-command launcher for macOS and Linux (sets the classpath for you)
- `run.bat` — one-command launcher for Windows
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/16-student-management-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java CollegeApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why is 'not yet marked' different from 'scored zero', and how does the code keep them apart?
2. A UNIQUE constraint covers student and course together. Why enforce that in the database rather than checking first in Java?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add a transcript view: every course a student took, with marks and the final grade.**

> Hint: A join from enrolment to course, ordered by term.

**2. Stop a student enrolling in a course whose prerequisite they have not passed.**

> Hint: A prerequisite table, and a rule in the service layer.

**3. Enforce a maximum class size when enrolling.**

> Hint: Count the current enrolments inside the same transaction as the insert.

**4. Add a class ranking that handles ties correctly.**

> Hint: Two students on the same average should share a rank.

## Answers

**Check 1.** Why is 'not yet marked' different from 'scored zero', and how does the code keep them apart?

One is a missing fact and the other is a fact. Averaging them together punishes students who have not sat the paper. The column is nullable, the code checks wasNull() straight after reading it, and unmarked enrolments are left out of the average rather than counted as failures.

**Check 2.** A UNIQUE constraint covers student and course together. Why enforce that in the database rather than checking first in Java?

A check followed by an insert has a gap: two enrolments submitted at the same instant both pass the check and both insert. The constraint is evaluated as part of the insert, so the second one fails no matter how close together they arrive.

**Exercise 1.** Add a transcript view: every course a student took, with marks and the final grade.

Show unmarked courses as pending rather than blank, and put the credit-weighted average at the bottom. The empty case - a student who has enrolled in nothing - needs its own message.

**Exercise 2.** Stop a student enrolling in a course whose prerequisite they have not passed.

Look up the prerequisite, check for a passing mark, and throw the same RuleException the other rules use. Decide what a pending mark means here and say so in the message.

**Exercise 3.** Enforce a maximum class size when enrolling.

Count and insert inside one transaction, so two students cannot both take the last seat. This is the same race the seat booking in project 18 solves - compare the two approaches.

**Exercise 4.** Add a class ranking that handles ties correctly.

Sort by the weighted average and assign the same rank to equal values, then decide whether the next rank skips ahead. Both conventions exist; the mistake is picking one by accident.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
