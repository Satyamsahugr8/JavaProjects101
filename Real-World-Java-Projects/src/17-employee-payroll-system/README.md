# 17 · Employee Payroll System

> Payslips nobody types by hand, and a monthly run that is all or nothing.

**Advanced** · about 90 minutes · worth doing first: project 16

A complete payroll application. Departments, staff and payslips live in an embedded SQL database, and the Swing interface covers the staff list, the departments and a payroll desk. Every figure on a payslip is computed - allowances as a percentage of basic, provident fund as a deduction, income tax worked out on the annual figure and spread across twelve months. The monthly run writes every payslip inside one transaction, so a failure halfway through leaves nobody paid rather than half the company.

### The mistake this avoids: Storing what you can work out, and working out what you should store

Allowances are computed from the basic pay, so they are never stored - change the rule and every future payslip follows. The payslip itself is the opposite: once it is issued it is a record of what was actually paid, so its numbers are frozen. Knowing which side of that line a value belongs on is most of payroll.

## What you'll learn

- computed money columns and rounding
- all-or-nothing batch transactions
- UNIQUE constraints as a business rule
- grouped cost reporting in SQL

## What it does

- Swing UI: overview, employees, departments and payroll tabs
- Payslips computed from basic salary: HRA, DA, PF and tax slabs
- Monthly payroll run for the whole company in a single transaction
- Nobody can be paid twice for the same month, enforced by the schema
- Cost by department, tax deducted by month, and per-employee history

## How it works

1. Db builds the schema, including the UNIQUE pair that stops a double payment.
2. Payslip.compute() applies the allowances, the provident fund and the tax slabs.
3. PayrollService runs the month in one transaction and rolls the lot back on failure.
4. The Swing panels call the service, so no screen does arithmetic of its own.

## Files in this project

- `Db.java` — database layer - connection settings, schema creation and the starting staff list
- `Department.java` — model - one department, as a Java record
- `Employee.java` — model - one member of staff, joined to their department
- `Payslip.java` — model - a month's pay, and the calculation that produces every figure on it
- `DepartmentDao.java` — data access - department SQL and the check that blocks closing a staffed one
- `EmployeeDao.java` — data access - the staff list, joined to departments
- `PayslipDao.java` — data access - payslips, cost totals and the transaction-aware insert
- `PayrollService.java` — service layer - payroll rules and the all-or-nothing monthly run
- `PayrollApp.java` — entry point - opens the UI, or runs the headless self-test
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI - the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI - headcount, cost this month, and cost by department
- `EmployeesPanel.java` — UI - the staff list, with search and payslip history
- `DepartmentsPanel.java` — UI - manage departments
- `PayrollPanel.java` — UI - preview a payslip, pay one person, or run the whole month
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
cd src/17-employee-payroll-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java PayrollApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. A UNIQUE constraint covers employee and month together. What does it actually stop?
2. The whole month's payroll runs as a single transaction. Why not commit each payslip as it is calculated?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add a loan deduction that stops automatically once the loan is repaid.**

> Hint: Track the outstanding balance, and deduct the smaller of the instalment and what is left.

**2. Support a mid-month joiner, paid only for the days worked.**

> Hint: The joining date is on the employee record.

**3. Produce a payslip as a printable file rather than a table row.**

> Hint: Earnings on one side, deductions on the other, net pay at the bottom.

**4. Make the tax slabs data rather than code, so a budget change is a table edit.**

> Hint: A table of lower bound, upper bound and rate, read at calculation time.

## Answers

**Check 1.** A UNIQUE constraint covers employee and month together. What does it actually stop?

Paying the same person twice for the same month - which is exactly what a retried click or a job that runs again after a crash would otherwise do. The constraint means the second attempt fails at the database rather than quietly issuing a second payslip.

**Check 2.** The whole month's payroll runs as a single transaction. Why not commit each payslip as it is calculated?

Because a failure halfway through would leave some staff paid and others not, with no safe way to re-run: repeat it and the first group is paid twice. All or nothing means a failed run can simply be fixed and started again.

**Exercise 1.** Add a loan deduction that stops automatically once the loan is repaid.

Reduce the balance inside the same transaction that writes the payslip, so the two can never disagree. The final instalment being smaller than the rest is the case to get right.

**Exercise 2.** Support a mid-month joiner, paid only for the days worked.

Prorate the basic by days worked over days in the month, and let the allowances follow from the prorated figure. Write down whether you count calendar days or working days, because both are defensible and only one is what your rule means.

**Exercise 3.** Produce a payslip as a printable file rather than a table row.

Generate HTML and open it in the browser, or write plain text. The layout is the easy half; the useful half is showing how every number was derived.

**Exercise 4.** Make the tax slabs data rather than code, so a budget change is a table edit.

Store the slabs with the year they apply to and select by the payslip's year. Old payslips then keep computing under the rules that existed when they were issued, which is the behaviour an auditor expects.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
