# ByteMart · Real-World Java Projects

**23 projects · 6 categories · 100% pure Java.**

Every project is a self-contained folder you compile and run on its own — no Maven, no Gradle, no dependencies, nothing to download. Each one ships with a built-in demo or self-test, so you see it working the moment you run it. Each folder has its own detailed `README.md`.

## What you need

A JDK, Java 17 or newer. Check with:

```bash
java -version
javac -version
```

If `javac` is missing you have a runtime but not a full JDK — install one (for example Eclipse Temurin, or `openjdk-21-jdk` on Debian/Ubuntu).

## The one bundled library

Almost every project needs nothing but the JDK. The end-to-end systems also use an embedded SQL database, and its jar ships with the pack in `lib/` — nothing to download, nothing to install, and it works offline:

- `lib/h2-2.2.224.jar` — the H2 database engine and its JDBC driver, in one file

Those projects put it on the classpath for you through `run.sh` (macOS and Linux) or `run.bat` (Windows). The database itself is created the first time you run them, in a `data/` folder inside the project.

## How to run any project

Move into the project's folder, compile every source file, and run its main class:

```bash
cd src/01-http-file-server
javac *.java
java StaticServer selftest
```

The exact class to run and any arguments are on each project's card in the PDF and at the top of its own `README.md`.

## How the projects run

- **Console demos** — most projects. Running with no arguments plays a scripted demo with sample data and prints the results. Many also accept real arguments (a file, a name, a password) to use for real.
- **Servers** — the web server, REST API and chat server. Run them with `selftest` to see a built-in check, or start them for real and they serve continuously until you stop them with `Ctrl+C`. Open the printed URL in a browser or hit it with `curl`.
- **End-to-end systems** — 6 full applications with a Swing interface on top of a service layer, DAO classes and a real SQL database. Launch with `./run.sh`, or `./run.sh selftest` to exercise the whole stack in the terminal without opening a window.
- **Desktop apps** — 3 Swing projects that open a window. They need a machine with a screen; they will not run on a headless server.

## The projects

### Servers & Networking

- **01 · HTTP File Server** *(server)* — Serve a folder over HTTP using the JDK's own web server.  
  `src/01-http-file-server/`
- **02 · REST Task API** *(server)* — A JSON REST API with in-memory CRUD — zero dependencies.  
  `src/02-rest-task-api/`
- **03 · Multi-threaded Chat** *(server)* — A TCP chat server that broadcasts to every connected client.  
  `src/03-chat-server/`

### Security & Files

- **04 · AES File Encryptor** — Password-protect any file with authenticated AES-256, streamed a chunk at a time.  
  `src/04-aes-file-encryptor/`
- **05 · Password Vault** — An encrypted secrets store, unlocked by one master password.  
  `src/05-password-vault/`
- **06 · Duplicate File Finder** — Finds identical files by reading as few of them as possible.  
  `src/06-duplicate-file-finder/`

### Data & Text Tools

- **07 · Expense Tracker** — Track spending, persist to CSV, and get a budget report.  
  `src/07-expense-tracker/`
- **08 · Web Log Analyzer** — Streams an access log of any size and answers the questions you actually ask of it.  
  `src/08-web-log-analyzer/`
- **09 · Markdown to HTML** — A Markdown converter that writes a finished, styled page - or pipes a fragment.  
  `src/09-markdown-to-html/`

### Desktop Apps

- **10 · Markdown Editor** *(GUI)* — Type Markdown on the left, see live HTML on the right.  
  `src/10-markdown-editor/`
- **11 · File Explorer** *(GUI)* — Browse your filesystem in a tree, with details on the right.  
  `src/11-file-explorer/`
- **12 · Snake Game** *(GUI)* — The arcade classic — a real game loop with Swing.  
  `src/12-snake-game/`

### Management Systems

- **13 · Hospital Management System** — A complete desktop system: Swing UI, service layer, DAOs and a real SQL database.  
  `src/13-hospital-management-system/`
- **14 · Hotel Reservation System** — Rooms, guests and stays - with SQL that knows which dates clash.  
  `src/14-hotel-reservation-system/`
- **15 · Inventory Management System** — A stock ledger where the numbers can never drift - guaranteed by transactions.  
  `src/15-inventory-management-system/`
- **16 · Student Management System** — Students, syllabus and results - with a credit-weighted GPA the database helps compute.  
  `src/16-student-management-system/`
- **17 · Employee Payroll System** — Payslips nobody types by hand, and a monthly run that is all or nothing.  
  `src/17-employee-payroll-system/`
- **18 · Railway Reservation System** — Finite seats, a shared PNR, and a party that travels together or not at all.  
  `src/18-railway-reservation-system/`

### APIs, Media & Dev Tools

- **19 · GitHub API Client** — Call a real REST API and parse its JSON — no libraries.  
  `src/19-github-api-client/`
- **20 · Image Toolkit** — Grayscale, thumbnail and watermark images — pure JDK.  
  `src/20-image-toolkit/`
- **21 · Folder Backup Tool** — Zip a folder, inspect the archive, restore it - with the classic zip attack blocked.  
  `src/21-folder-backup/`
- **22 · File Diff Tool** — A real diff: longest common subsequence, unified output, and the right exit codes.  
  `src/22-file-diff/`
- **23 · Concurrent Job Queue** — A worker-pool job runner with retries and graceful shutdown.  
  `src/23-job-queue/`

## Licence

For personal learning and portfolio use. Build on these freely and ship whatever you make with them.

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in
