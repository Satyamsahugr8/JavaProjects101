# 18 · Railway Reservation System

> Finite seats, a shared PNR, and a party that travels together or not at all.

**Advanced** · about 90 minutes · worth doing first: project 15

A complete reservation application. Trains and bookings live in an embedded SQL database, and the Swing interface gives you an enquiry counter, the timetable and a booking window. Seats are finite and counted by the database itself through a correlated subquery, seat numbers are handed out from the lowest free one, and a whole party is written under a single PNR inside one transaction - so if the train runs out halfway through, nobody in the group is left booked. Cancelling frees the seats again and pays a refund set by how late it is.

### The mistake this avoids: Counting seats in Java

Seats left comes from a subquery that counts live bookings for that train, evaluated as part of the same statement that reads the train. Loading the bookings and counting them in Java opens a window where someone else books, and the count you acted on was already stale when you printed it.

## What you'll learn

- correlated subqueries for live counts
- all-or-nothing transactions
- generated keys and seat allocation
- policy rules kept in one place

## What it does

- Swing UI: enquiry counter, timetable and booking window
- Seats free per train per date, counted in SQL
- Group booking on one PNR, written as a single transaction
- Overbooking rejected and rolled back - no partial reservations
- PNR lookup, cancellation with a tiered refund, and revenue reports

## How it works

1. Db builds the schema and indexes the PNR and the train-plus-date pair.
2. TrainDao counts live bookings with a correlated subquery to give seats left.
3. RailwayService allocates the lowest free seats and books the party in one transaction.
4. Booking.refundFor() holds the cancellation policy, so the fee is defined once.

## Files in this project

- `Db.java` — database layer - connection settings, schema, indexes and the starting timetable
- `Train.java` — model - one service on the timetable, as a Java record
- `Passenger.java` — model - somebody to be booked, before they have a seat
- `Booking.java` — model - one seat on one date, plus the cancellation refund policy
- `Availability.java` — model - a train paired with how many seats are still free
- `TrainDao.java` — data access - timetable SQL and the seats-left subquery
- `BookingDao.java` — data access - the seat map, PNR lookup and the money reports
- `RailwayService.java` — service layer - seat allocation, the booking transaction and refunds
- `RailwayApp.java` — entry point - opens the UI, or runs the headless self-test
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI - the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI - the enquiry counter: seats free on a date, revenue by train
- `TrainsPanel.java` — UI - manage the timetable
- `BookingsPanel.java` — UI - book a party, look up a PNR, and cancel it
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
cd src/18-railway-reservation-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java RailwayApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. A group of four books on one PNR, in one transaction. What is wrong with booking them one at a time?
2. Cancelled bookings keep their row instead of being deleted. What does that buy?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add a waiting list that promotes automatically when a booking is cancelled.**

> Hint: A status of waiting, plus a position, and a promotion step inside the cancel transaction.

**2. Add seat preferences: window, aisle, lower berth.**

> Hint: A seat is currently a number; give it attributes.

**3. Charge a cancellation fee that depends on the class of travel as well as the notice given.**

> Hint: The refund rule is already tiered by days; add a second dimension.

**4. Add a report of the busiest routes and the average occupancy per train.**

> Hint: GROUP BY on the bookings, joined to the trains.

## Answers

**Check 1.** A group of four books on one PNR, in one transaction. What is wrong with booking them one at a time?

A family could end up with two seats confirmed and two rejected, which is not a booking anyone wants. One transaction means the group either travels together or does not travel - and the rollback puts the partial seats back automatically.

**Check 2.** Cancelled bookings keep their row instead of being deleted. What does that buy?

The refund, the audit trail, and the ability to answer how full the train really got. A deleted row frees the seat and erases the fact that it was ever taken, so the refund has nothing to point at and the history is a lie.

**Exercise 1.** Add a waiting list that promotes automatically when a booking is cancelled.

On cancellation, take the lowest waiting position and confirm it in the same transaction. The interesting question is who gets the seat when two cancellations land at once - the lock decides, so make sure there is one.

**Exercise 2.** Add seat preferences: window, aisle, lower berth.

Store the type with the seat and match it when allocating, falling back gracefully when the preference cannot be met. Telling the passenger they got something other than they asked for is part of the feature, not an afterthought.

**Exercise 3.** Charge a cancellation fee that depends on the class of travel as well as the notice given.

Move the percentages into a small table keyed by class and notice period, and look them up. A rule that lives in a table can be shown to a customer; a rule buried in if-statements cannot.

**Exercise 4.** Add a report of the busiest routes and the average occupancy per train.

Let the database do the aggregation and fill the table from the result. Compare the query time against pulling every booking into Java and grouping there - the difference grows with the data, which is the lesson.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
