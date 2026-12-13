# 14 · Hotel Reservation System

> Rooms, guests and stays - with SQL that knows which dates clash.

**Advanced** · about 90 minutes · worth doing first: project 13

A complete front-desk application. The Swing interface has tabs for the desk itself, the rooms, the guest register and the bookings; behind it a service layer enforces the hotel's rules and DAO classes hold the SQL. The interesting part is availability: a room is free for a date range only when no live booking overlaps it, and that question is answered by the database with a NOT EXISTS subquery rather than by looping in Java.

### The mistake this avoids: Checking availability in Java instead of in the query

The obvious way to find a free room is to load the bookings and loop over them. Two clerks then check at the same moment, both see the room as free, and both book it. Asking the database for rooms with NOT EXISTS an overlapping booking makes the check and the decision one operation instead of two.

## What you'll learn

- date-range overlap in SQL
- layered architecture (UI, service, DAO)
- JDBC with PreparedStatement
- status life cycles and transactions

## What it does

- Swing UI: front desk, rooms, guests and reservations tabs
- Availability search that excludes any overlapping booking
- Booking life cycle: reserved, checked in, checked out, cancelled
- Rate snapshot at booking time, so later price changes do not rewrite old bills
- Occupancy percentage and revenue by room type, straight from SQL

## How it works

1. Db builds the schema and stocks the hotel with rooms, guests and live bookings.
2. RoomDao answers the availability question with a NOT EXISTS subquery over reservations.
3. HotelService holds the rules: no overlaps, no past check-ins, and a legal status order.
4. The Swing panels call the service, so the front desk never writes SQL.

## Files in this project

- `Db.java` — database layer - connection settings, schema creation and the opening-day data
- `Room.java` — model - one room, as a Java record
- `Guest.java` — model - one guest, as a Java record
- `Reservation.java` — model - a stay, including joined guest and room details, plus its night count
- `RoomDao.java` — data access - room SQL, including the availability subquery
- `GuestDao.java` — data access - guest SQL and a transaction-aware insert
- `ReservationDao.java` — data access - bookings, the clash check, occupancy and revenue aggregates
- `HotelService.java` — service layer - booking rules, the status life cycle and the walk-in transaction
- `HotelApp.java` — entry point - opens the UI, or runs the headless self-test
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI - the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI - occupancy, arrivals due today and revenue by room type
- `RoomsPanel.java` — UI - manage rooms and filter the list down to what is free
- `GuestsPanel.java` — UI - the guest register with search
- `ReservationsPanel.java` — UI - book stays and run check-in, check-out and cancellation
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
cd src/14-hotel-reservation-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java HotelApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The overlap test is check_in < ? AND check_out > ?, not BETWEEN. Why?
2. A booking stores the nightly rate at the time it was made. What breaks if it reads the room's current rate instead?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add an early checkout that recalculates the bill for the nights actually stayed.**

> Hint: The stored rate is per night, and the nights come from the two dates.

**2. Show an occupancy calendar: rooms down the side, the next fourteen days across.**

> Hint: One query for the range, then fill a grid from it.

**3. Add seasonal pricing: a rate that depends on the date.**

> Hint: A table of date ranges and multipliers, applied when the booking is created.

**4. Prevent two clerks booking the same room at the same instant, and prove it.**

> Hint: Project 15 uses SELECT ... FOR UPDATE for the same class of problem.

## Answers

**Check 1.** The overlap test is check_in < ? AND check_out > ?, not BETWEEN. Why?

Because a guest checking out on the 5th and another checking in on the 5th do not overlap - the room is free that day. Strict comparisons treat the stay as a half-open interval, which is what makes back-to-back bookings legal.

**Check 2.** A booking stores the nightly rate at the time it was made. What breaks if it reads the room's current rate instead?

Raising the rate would silently rewrite the price of every existing booking, including ones already paid. A guest quoted one price would be charged another, and last month's revenue figure would change every time someone edits a room.

**Exercise 1.** Add an early checkout that recalculates the bill for the nights actually stayed.

Set the checkout date to today, recompute nights, and record the adjusted total. Decide whether a partial night counts - and write the answer down in a comment, because the next reader will ask.

**Exercise 2.** Show an occupancy calendar: rooms down the side, the next fourteen days across.

Fetch bookings overlapping the window and mark each cell they cover. Colour the cells by status so a reserved room reads differently from an occupied one.

**Exercise 3.** Add seasonal pricing: a rate that depends on the date.

Look the multiplier up at booking time and store the resulting rate, exactly as the flat rate is stored now. The snapshot rule does not change just because the calculation got harder.

**Exercise 4.** Prevent two clerks booking the same room at the same instant, and prove it.

Lock the candidate room row inside the transaction before inserting the booking. To prove it, write a self-test that starts two threads racing for the last room and assert that exactly one succeeds.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
