# 13 · Hospital Management System

> A complete desktop system: Swing UI, service layer, DAOs and a real SQL database.

**Advanced** · about 90 minutes · worth doing first: project 07

A full end-to-end application, not a demo script. A Swing desktop interface with tabs for the dashboard, patients, doctors and appointments sits on top of a service layer holding the hospital's rules, DAO classes holding every SQL statement, and an embedded H2 database with a real schema, foreign keys and seed data. Your changes persist: close the app, reopen it, and everything is still there.

### The mistake this avoids: Building SQL by gluing strings together

Every statement here is a PreparedStatement with placeholders. A patient named O'Brien breaks a concatenated query outright, and a patient named '; DROP TABLE appointment; -- does considerably worse. Placeholders send the values separately from the command, so data can never be read as instructions.

## What you'll learn

- layered architecture (UI, service, DAO)
- JDBC with PreparedStatement
- SQL schema, joins and aggregates
- transactions and rollback

## What it does

- Swing UI with dashboard, patients, doctors and appointments tabs
- Embedded H2 database created and seeded on first run
- Full CRUD on patients and doctors, with validation
- Booking rules: no double-booking, no past dates, fee snapshot
- Billing, revenue by specialty and live dashboard counts

## How it works

1. Db creates the schema and seeds sample data on first launch, then hands out connections.
2. Each DAO owns the SQL for one table and maps rows to objects with PreparedStatements.
3. HospitalService holds the rules - validation, double-booking checks, the walk-in transaction.
4. The Swing panels call the service only, so the interface never touches SQL.

## Files in this project

- `Db.java` — database layer — connection settings, schema creation and the seed data
- `Patient.java` — model — one row of the patient table as an object
- `Doctor.java` — model — one row of the doctor table as an object
- `Appointment.java` — model — a booking, including the joined patient and doctor names
- `PatientDao.java` — data access — every SQL statement for patients, including a transaction-aware insert
- `DoctorDao.java` — data access — SQL for doctors, and the check that blocks deleting one with history
- `AppointmentDao.java` — data access — bookings, join queries, slot checks and the revenue aggregates
- `HospitalService.java` — service layer — the hospital's rules, billing, reports and the walk-in transaction
- `HospitalApp.java` — entry point — opens the UI, or runs the headless self-test
- `run.sh` — one-command launcher for macOS and Linux (sets the classpath for you)
- `run.bat` — one-command launcher for Windows
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI — the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI — live counts, today's schedule and revenue by specialty
- `PatientsPanel.java` — UI — register, search, edit, delete patients and view a bill
- `DoctorsPanel.java` — UI — manage the doctor roster and consultation fees
- `AppointmentsPanel.java` — UI — book visits and mark them completed or cancelled
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/13-hospital-management-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java HospitalApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The appointment fee is copied onto the appointment rather than read from the doctor each time. Why?
2. Registering a patient and booking their first appointment happens inside one transaction. What is the failure this prevents?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add a cancel action that frees the slot and records why it was cancelled.**

> Hint: A status column beats deleting the row.

**2. Stop a doctor being booked outside their working hours.**

> Hint: This is a rule, so it belongs in the service layer next to the existing ones.

**3. Add a report tab: revenue by doctor and by month.**

> Hint: One SQL query with GROUP BY does the work the Java loop would.

**4. Add a patient history view showing every visit and the running total billed.**

> Hint: A join from patient to appointment, ordered by date.

## Answers

**Check 1.** The appointment fee is copied onto the appointment rather than read from the doctor each time. Why?

Because the doctor's fee will change, and last month's bill must not change with it. Storing the value at the moment of the transaction is how records stay true to what actually happened - the same reason an invoice keeps its own prices.

**Check 2.** Registering a patient and booking their first appointment happens inside one transaction. What is the failure this prevents?

A patient in the database with no appointment, or worse, an appointment pointing at a patient row that was never committed. Either the whole thing happens or none of it does; there is no half-registered state for someone to trip over later.

**Exercise 1.** Add a cancel action that frees the slot and records why it was cancelled.

Mark the appointment cancelled with a reason and a timestamp, and exclude cancelled rows from the double-booking check. Keeping the row means you can still answer how many cancellations happened last month.

**Exercise 2.** Stop a doctor being booked outside their working hours.

Store start and end times per doctor, check the requested slot against them, and throw the same RuleException the other rules use. Consistent failures are what let the UI show every error the same way.

**Exercise 3.** Add a report tab: revenue by doctor and by month.

Group in the query and fill a table model from the result. Compare it with doing the same grouping in Java over every row - the query wins because the database never sends the rows it does not need.

**Exercise 4.** Add a patient history view showing every visit and the running total billed.

Select the visits with the doctor's name joined in, and accumulate the total as you fill the table. Then check what happens for a patient with no visits - an empty table with a clear message, not a blank panel.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
