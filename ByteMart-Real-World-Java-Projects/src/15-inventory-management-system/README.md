# 15 · Inventory Management System

> A stock ledger where the numbers can never drift - guaranteed by transactions.

**Advanced** · about 90 minutes · worth doing first: project 14

A full stock-control application. Products, suppliers and a movement ledger sit in an embedded SQL database, and the Swing interface gives you an overview screen, the catalogue, the supplier list and a goods-in/goods-out desk. The heart of it is one rule: a ledger entry and the stock figure it changes are written inside a single transaction, so the two can never disagree - and issuing more than you hold is refused and rolled back.

### The mistake this avoids: Read, change, write - with a gap in the middle

Issuing stock means reading the quantity, subtracting, and writing it back. Two issues running at once both read 10, both write 8, and four units vanish from the record while eight left the shelf. SELECT ... FOR UPDATE holds the row until the transaction ends, so the second issue waits and reads the truth.

## What you'll learn

- transactions with commit and rollback
- SELECT ... FOR UPDATE row locking
- layered architecture (UI, service, DAO)
- aggregate reporting in SQL

## What it does

- Swing UI: overview, products, suppliers and stock movement tabs
- Goods in and goods out written as atomic transactions
- Stock can never go negative - over-issue is rejected and rolled back
- Low-stock list driven by each product's own re-order level
- Stock valuation, value by supplier and most-issued reports

## How it works

1. Db builds the schema and stocks the store room with suppliers, products and history.
2. ProductDao reads the stock figure with FOR UPDATE so a movement cannot race another.
3. InventoryService writes the ledger entry and the stock change in one transaction.
4. The Swing panels call the service; the catalogue shows stock but never edits it directly.

## Files in this project

- `Db.java` — database layer - connection settings, schema creation and the starting stock
- `Supplier.java` — model - one supplier, as a Java record
- `Product.java` — model - a catalogue line, with its own low-stock and value calculations
- `StockMovement.java` — model - one goods-in or goods-out ledger entry
- `SupplierDao.java` — data access - supplier SQL, including the check that blocks deleting one in use
- `ProductDao.java` — data access - catalogue SQL, the low-stock query and stock valuation
- `MovementDao.java` — data access - the ledger, written only on a caller's transaction
- `InventoryService.java` — service layer - the rules, and the transaction that keeps ledger and stock in step
- `InventoryApp.java` — entry point - opens the UI, or runs the headless self-test
- `Refreshable.java` — small interface letting each tab reload itself from the database
- `MainWindow.java` — UI - the window shell: tabs, menu bar and status bar
- `DashboardPanel.java` — UI - stock value, shortages and value by supplier
- `ProductsPanel.java` — UI - the catalogue, with search, low-stock filter and per-product history
- `SuppliersPanel.java` — UI - manage the supplier list
- `StockPanel.java` — UI - the goods-in / goods-out desk and the running ledger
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
cd src/15-inventory-management-system
javac -cp ../../lib/h2-2.2.224.jar *.java
java InventoryApp selftest
```

This runs the built-in demo end to end with no setup.

> **Windows:** separate classpath entries with `;` instead of `:` — or just use the included `run.bat`. On macOS and Linux, `./run.sh` does the same thing.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The ledger entry and the stock change are written in one transaction. Why can they never be separate?
2. Ledger rows are never deleted - a mistake is fixed with a reversing entry. Why?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add a reorder level per item and flag anything that falls below it.**

> Hint: One column, one comparison, and a filter on the dashboard.

**2. Add stock transfers between two locations as a single transaction.**

> Hint: One movement out, one movement in, and they must both commit or neither.

**3. Report the value of the stock using weighted average cost.**

> Hint: The ledger already holds every receipt with its price.

**4. Write a self-test that proves the row lock works.**

> Hint: Two threads, one item, more units requested than exist.

## Answers

**Check 1.** The ledger entry and the stock change are written in one transaction. Why can they never be separate?

Because they are two halves of one fact. A ledger entry without the stock change says goods moved when they did not; a stock change without the entry leaves a quantity nobody can explain. Committing them together means the records can never disagree.

**Check 2.** Ledger rows are never deleted - a mistake is fixed with a reversing entry. Why?

Because the ledger is the history, and history is what you audit. Deleting a row makes the current number right and destroys the ability to explain how it got there. A reversal leaves both the error and the correction visible.

**Exercise 1.** Add a reorder level per item and flag anything that falls below it.

Store the level with the item, compare after every movement, and list the items below it. Showing how many units short they are is more useful than a plain warning.

**Exercise 2.** Add stock transfers between two locations as a single transaction.

Lock both rows in a consistent order - always the lower id first - then write both entries. The ordering rule is what stops two simultaneous transfers deadlocking against each other.

**Exercise 3.** Report the value of the stock using weighted average cost.

Recompute the average cost on each receipt and store it with the item. Then compare that number with the naive 'latest price times quantity' and work out which one you would defend to an accountant.

**Exercise 4.** Write a self-test that proves the row lock works.

Start both issues at once and assert that one succeeds, one is rejected, and the final quantity is never negative. Run it with the lock removed to watch it fail - that is the part worth seeing.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Management Systems.
